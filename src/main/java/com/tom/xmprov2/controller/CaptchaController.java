package com.tom.xmprov2.controller;

import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.service.CaptchaService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CaptchaController {

    @Resource
    private CaptchaService captchaService;

    /** 获取图形验证码：返回 { captchaId, image(dataURL) } */
    @GetMapping("/captcha")
    public Result captcha() {
        return Result.success(captchaService.generate());
    }
}
