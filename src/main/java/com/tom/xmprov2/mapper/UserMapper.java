package com.tom.xmprov2.mapper;

import com.tom.xmprov2.entity.User;
import org.apache.ibatis.annotations.Select;

public interface UserMapper {
    /*
    *按用户名查询(登录校验,注册要用)
    * 用@Select注解的方式写SQL更简洁,简单的SQL用注解,复杂SQL写xml里
    * */
    @Select("select * from user where username = #{username}")
    User selectByUsername(String username);
    /*
    * 按id查询(登录后的操作,id是主键用主键查询速率快)
    * */
    @Select("select * from user where id = #{id}")
    User selectById(Integer id);

    void insert(User user);

    void update(User user);

}
