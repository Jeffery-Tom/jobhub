package com.tom.xmprov2.config;

import com.tom.xmprov2.interceptor.LoginInterceptor;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private LoginInterceptor loginInterceptor;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    //重写 addInterceptors —— 意思是"我要注册拦截器
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")              // 拦所有请求
                .excludePathPatterns(                // 但这些放行
                        "/user/login",
                        "/user/register",
                        "/position/list",
                        "/position/detail/**",
                        "/position/all",
                        "/company/list",
                        "/company/detail/**",
                        "/uploads/**",
                        "/error"
                );
    }

    @Override
    //把 uploads 目录映射成静态资源：浏览器访问 /uploads/xxx 就能拿到上传的文件
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir);
    }

    /*
    * 解决跨域问题
    * */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

}
