package com.tom.xmprov2.controller;


import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.dto.LoginDTO;
import com.tom.xmprov2.dto.ProfileUpdateDTO;
import com.tom.xmprov2.dto.RegisterDTO;
import com.tom.xmprov2.entity.User;
import com.tom.xmprov2.entity.Vo.LoginVO;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.service.CaptchaService;
import com.tom.xmprov2.service.UserService;
import com.tom.xmprov2.utils.JwtUtil;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    @Resource
    private JwtUtil jwt;

    @Resource
    private CaptchaService captchaService;

    /*
    * 注册 相当于新增 POST请求
    * */
    @PostMapping("/register")
    public Result register(@RequestBody @Valid RegisterDTO dto) {
        if (!captchaService.verify(dto.getCaptchaId(), dto.getCaptchaCode())) {
            throw new CustomException("400", "验证码错误或已过期");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setRole(dto.getRole());
        userService.register(user);
        return Result.success();
    }

    /*
    * 登录 POST
    * */
    @PostMapping("/login")
    public Result login(@RequestBody @Valid LoginDTO dto) {
        if (!captchaService.verify(dto.getCaptchaId(), dto.getCaptchaCode())) {
            throw new CustomException("400", "验证码错误或已过期");
        }
        User db = userService.login(dto.getUsername(), dto.getPassword());

        LoginVO vo = new LoginVO();
        //生成token
        String token = jwt.generateToken(db.getId(), db.getRole());
        vo.setToken(token);
        vo.setUserId(Long.valueOf(db.getId()));
        vo.setUsername(db.getUsername());
        vo.setRole(db.getRole());

        return Result.success(vo);
    }

    /*
    * 当前登录用户的完整资料（不含密码）
    * */
    @GetMapping("/me")
    public Result me() {
        return Result.success(userService.profile());
    }

    /*
    * 更新个人资料（只更新非空字段）
    * */
    @PutMapping("/profile")
    public Result updateProfile(@RequestBody @Valid ProfileUpdateDTO dto) {
        userService.updateProfile(dto);
        return Result.success();
    }

    /*
    * HR 查看求职者简历
    * */
    @GetMapping("/resume/{userId}")
    public Result resume(@PathVariable Integer userId) {
        return Result.success(userService.resume(userId));
    }

}
