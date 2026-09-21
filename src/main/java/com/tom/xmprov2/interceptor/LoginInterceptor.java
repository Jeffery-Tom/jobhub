package com.tom.xmprov2.interceptor;

import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.utils.JwtUtil;
import com.tom.xmprov2.common.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    /** 进 Controller 之前执行 */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {

        // ① 跨域预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // ② 从请求头拿 token
        String token = request.getHeader("Authorization");

        // ③ 没带令牌 → 拒绝
        if (token == null || token.isBlank()) {
            throw new CustomException("401","未登录，请先登录");
        }

        // ④ 兼容前端加的 "Bearer " 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // ⑤ 验令牌，取出 userId 放进 ThreadLocal
        Claims claims = jwtUtil.parseToken(token);
        Long userId = Long.valueOf(claims.getSubject());
        UserContext.set(Integer.valueOf(claims.getSubject()), claims.get("role", String.class));


        // ⑥ 放行，请求继续走到 Controller
        return true;
    }

    /** 请求彻底结束后执行（一定会执行） */
    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.remove();     // 必须清，否则线程复用会串号
    }
}
