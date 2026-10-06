package com.tom.xmprov2.exception;

import com.tom.xmprov2.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j //Lombok,直接用log.error()打日志
//@RestControllerAdvice核心注解 = @ControllerAdvice + @ResponseBody。
// 作用是对所有 @RestController 生效，并且返回值自动转 JSON
@RestControllerAdvice
public class GlobalExceptionHandler {

    //处理自己的CustomException异常
    @ExceptionHandler(CustomException.class)
    public Result handleCustomException(CustomException e){
        log.error("业务异常:{}",e.getMessage());//给我们自己看,日志打印在控制台上
        return Result.error(e.getCode(),e.getMessage());//把错误提示返回给用户看
    }

    //处理 @Valid 参数校验失败的异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleValidException(MethodArgumentNotValidException e){
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage())
                .findFirst()
                .orElse("参数校验失败");
        log.warn("参数校验失败:{}", msg);
        return Result.error("500", msg);
    }

    //处理未知的全局系统异常
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e){
        log.error("系统异常:",e);
        return Result.error("500","系统异常,请联系客服");
        //这里不能返回e.getMessage()否则会引发安全问题!
    }

    /**
     * 处理"资源不存在"（浏览器自动要 favicon.ico、访问了不存在的路径）
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Result handleNoResource(NoResourceFoundException e) {
        log.warn("请求的资源不存在：{}", e.getResourcePath());//warn级别,以免污染日志
        return Result.error("404", "请求的接口不存在");
    }
}
