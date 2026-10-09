package com.tom.xmprov2.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tom.xmprov2.common.UserContext;
import com.tom.xmprov2.entity.Company;
import com.tom.xmprov2.entity.Position;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.mapper.CompanyMapper;
import com.tom.xmprov2.mapper.PositionMapper;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Random;

@Service
public class PositionService {
    @Resource
    private PositionMapper positionMapper;
    @Resource
    private CompanyMapper companyMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ObjectMapper objectMapper; // Spring Boot 自动配好的，支持 LocalDateTime

    private static final String KEY_PREFIX = "position:detail:";

    /** HR 发布职位 */
    public Integer create(Position position) {
        Integer userId = UserContext.get();
        if (!"HR".equals(UserContext.getRole())) {
            throw new CustomException("403", "只有招聘者才能发布职位");
        }
        // ★ 公司必须是自己的，不能替别人家公司发职位
        Company company = companyMapper.selectById(position.getCompanyId());
        if (company == null) throw new CustomException("404", "公司不存在");
        if (!company.getHrId().equals(userId)) {
            throw new CustomException("403", "不能替别的公司发布职位");
        }
        position.setHrId(userId);      // 从 token 取，不信前端
        position.setStatus(1);         // 默认上架
        positionMapper.insert(position);
        return position.getId();
    }

    /** HR 查看自己发布的职位（含下架） */
    public List<Position> myList() {
        if (!"HR".equals(UserContext.getRole())) {
            throw new CustomException("403", "只有招聘者才能查看");
        }
        return positionMapper.selectByHrId(UserContext.get());
    }

    /** 列表：分页 + 条件筛选（公开） */
    public PageInfo<Position> list(String city, String education, String keyword,
                                   Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);          // ① 开启分页
        List<Position> list = positionMapper.selectByCondition(city, education, keyword);  // ② 紧跟查询
        return new PageInfo<>(list);                      // ③ 包装结果
    }

    /** 全量上架职位（供 AI 建索引拉取，公开） */
    public List<Position> allOnline() {
        return positionMapper.selectAllOnline();
    }

    /** 详情（公开，带缓存，浏览量+1） */
    public Position detail(Integer id) {
        String key = KEY_PREFIX + id;

        // ① 先查缓存
        String json = stringRedisTemplate.opsForValue().get(key);
        if (json != null) {
            if (json.isEmpty()) {                       // 空值标记 → 防穿透
                throw new CustomException("404", "职位不存在");
            }
            try {
                return objectMapper.readValue(json, Position.class);
            } catch (Exception e) {
                stringRedisTemplate.delete(key);        // 缓存坏了就删掉，往下走数据库
            }
        }

        // ② 缓存没有 → 查数据库
        Position p = positionMapper.selectById(id);
        if (p == null) {
            // 空结果也缓存 5 分钟，防止有人疯狂刷不存在的 id
            stringRedisTemplate.opsForValue().set(key, "", Duration.ofMinutes(5));
            throw new CustomException("404", "职位不存在");
        }

        // ③ 塞进缓存：10 分钟 + 随机 0~5 分钟
        try {
            stringRedisTemplate.opsForValue().set(key,
                    objectMapper.writeValueAsString(p),
                    Duration.ofMinutes(10).plusSeconds(new Random().nextInt(300)));
        } catch (Exception e) {
            // 缓存写失败不影响主流程，最多慢一点
        }

        positionMapper.incrViews(id);
        return p;
    }


    public void update(Position position) {
        checkOwner(positionMapper.selectById(position.getId()));
        positionMapper.update(position);
        evictCache(position.getId());//缓存一致性（改数据时删缓存）
    }

    /** 上架/下架 */
    public void updateStatus(Integer id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new CustomException("500", "状态只能是0(下架)或1(上架)");
        }
        checkOwner(positionMapper.selectById(id));
        positionMapper.updateStatus(id, status);
        evictCache(id);//缓存一致性（改数据时删缓存）
    }

    public void delete(Integer id) {
        checkOwner(positionMapper.selectById(id));
        positionMapper.deleteById(id);
        evictCache(id);//缓存一致性（改数据时删缓存）
    }

    private void checkOwner(Position db) {
        if (db == null) throw new CustomException("404", "职位不存在");
        if (!db.getHrId().equals(UserContext.get())) {
            throw new CustomException("403", "无权操作别人的职位");
        }
    }

    /** 删除某个职位的缓存（Cache-Aside 模式：先更新数据库，再删缓存） */
    private void evictCache(Integer id) {
        stringRedisTemplate.delete(KEY_PREFIX + id);
    }

}
