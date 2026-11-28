package com.tom.xmprov2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.client.RestTemplate;

@Configuration
public class BeanConfig {
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** 调用 Python AI 服务用；SSE 为长连接，读超时放宽到 10 分钟，避免无限阻塞线程 */
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);            // 连接超时 10s
        factory.setReadTimeout(10 * 60 * 1000);       // 读超时 10 分钟（与 SseEmitter 一致）
        return new RestTemplate(factory);
    }
}
