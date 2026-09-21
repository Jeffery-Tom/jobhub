# JobHub 直聘平台

仿 BOSS 直聘的双角色招聘平台后端，支持求职者投递简历、HR 发布职位与处理投递的全流程。

## 技术栈

- Spring Boot 3.5.7 + Java 21
- MyBatis 3.0.3 + MySQL 8
- Redis（Spring Data Redis）
- JWT（jjwt 0.12.3）
- BCrypt 密码加密
- PageHelper 分页
- Lombok

## 功能模块

| 模块 | 说明 |
|---|---|
| 用户 | 双角色注册登录（SEEKER 求职者 / HR 招聘者），JWT 鉴权 |
| 公司 | 公司 CRUD，HR 与公司绑定，浏览量统计 |
| 职位 | 职位发布、分页列表、条件筛选、上下架 |
| 投递 | 投递简历、状态流转、防重复投递 |

## 核心设计

**1. JWT 无状态鉴权**
登录成功后签发 token（payload 携带 userId 与 role），请求经拦截器校验签名与有效期，解析出的用户信息存入 ThreadLocal，业务层随时取用，请求结束后清理避免线程复用导致串号。

**2. 密码安全**
使用 BCrypt 加盐哈希存储，慢哈希 + 随机盐，防彩虹表与暴力破解。

**3. 水平越权防护**
用户身份一律从 token 解析（UserContext），不信任前端传参；修改/删除操作校验数据归属，HR 只能操作自己的公司与职位。

**4. 投递幂等**
数据库唯一索引 `(user_id, position_id)` 保证同一用户对同一职位只能有一条记录，捕获 `DuplicateKeyException` 返回友好提示，解决并发下"先查后插"的竞态问题；插入记录与投递数自增由 `@Transactional` 保证一致性。

**5. 投递状态机**
预定义合法流转路径（待处理→已查看→邀约面试/不合适），非法流转直接拒绝，避免业务数据错乱。

**6. Redis 缓存**
职位详情采用 Cache-Aside 模式：读时先缓存后数据库，写时先更新数据库再删除缓存。空值缓存防缓存穿透，随机过期时间防缓存雪崩。

## 数据库

核心表：`user`、`company`、`position`、`application`

其中 `application` 建有唯一索引：
```sql
ALTER TABLE application ADD UNIQUE KEY uk_user_position (user_id, position_id);
