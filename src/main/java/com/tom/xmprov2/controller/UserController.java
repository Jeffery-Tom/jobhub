package com.tom.xmprov2.controller;


import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.entity.User;
import com.tom.xmprov2.entity.Vo.LoginVO;
import com.tom.xmprov2.service.UserService;
import com.tom.xmprov2.utils.JwtUtil;
import com.tom.xmprov2.utils.UserContext;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private JwtUtil jwt;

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

    //注入jwt

    @PostMapping("/login")
    public Result login(@RequestBody User user ) {
        User db = userService.login(user.getUsername(), user.getPassword());

        LoginVO vo = new LoginVO();
        String token = jwt.generateToken(Long.valueOf(db.getId()), db.getUsername());
        vo.setToken(token);
        vo.setUserId(Long.valueOf(db.getId()));
        vo.setUsername(db.getUsername());
        vo.setRole(db.getRole());

        return Result.success(vo);
    }

    @GetMapping("/me")
    public Result me() {
        return Result.success(UserContext.get());
    }


}
