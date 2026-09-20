package com.tom.xmprov2.controller;


import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.entity.User;
import com.tom.xmprov2.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    /*
    * 注册 相当于新增 POST请求
    * */
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        userService.register(user);
        return Result.success();
    }

    /*
    * 登录 POST
    * */
    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        User db = userService.login(user.getUsername(), user.getPassword());

        //注意密码不要返回给前端!(安全意识)
        //怎么保证接口安全,除了token之外,敏感字段不返回
        db.setPassword(null);

        return Result.success(db);

    }

}
