package com.tom.xmprov2.service;

import com.tom.xmprov2.entity.User;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.mapper.UserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordEncoder passwordEncoder;//BCrypt
    /*
    * 用户先注册
    * */
    public void register(User user) {

        /*
         * 注册不仅仅查重,还要检验必填字段,最重要的是检验 role
         * */

        //1.检验必填字段(账号密码不能为空)
        //有一个为空,直接返回错误信息
        if(!StringUtils.hasText(user.getUsername()) || !StringUtils.hasText(user.getPassword())){
            throw new CustomException("500","账号密码不能为空!");
        }

        //2.身份验证 role
        //身份不一致,返回错误信息,不能相信前端传的
        if(!"SEEKER".equals(user.getRole()) && !"HR".equals(user.getRole())){
            throw new CustomException("500","注册身份不合法!");
        }


        //3.查询账号是否存在
        User exist = userMapper.selectByUsername(user.getUsername());
        //存在,无法注册
        if(exist != null){
            throw new CustomException("500","账号已存在!");
        }
        //不存在,注册落库
        user.setPassword(passwordEncoder.encode(user.getPassword()));//BCrypt加密
        userMapper.insert(user);
        log.info("新用户注册成功，id={}, role={}", user.getId(), user.getRole());//可写可不写 打印在控制台上
    }
    /*
     * 登录
     * return 用户信息
     * 要判断返回值什么类型 得知道谁需要什么 比如这里登录成功后要干嘛：生成 token，token 里要放 userId 和 role。
     * 那么Controller就会调用这个方法,拿到返回值之后再生成token之类的
    * */
    public User login(String username, String password) {
        User db = userMapper.selectByUsername(username);
        //1.校验身份
        //2.账号或密码不一整,登录失败
        //先判空,防NPE
        if (db == null){
            throw new CustomException("500","账号或密码错误,请重试!");
        }


        //为什么不用比较username了?
        //因为一开始就是通过username来查询的user 所以多余比较username
        //正确的登录逻辑：只需要比密码
        if(!passwordEncoder.matches(password, db.getPassword())){//BCrypt加密
            throw new CustomException("500","账号或密码错误,请重试!");
        }
        //3.登陆成功
        return db;
    }
}
