package com.tom.xmprov2.controller;

import com.tom.xmprov2.common.Result;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * AI 搜索入口（公开）。
 * Java 只做鉴权网关 + 转发：前端 → /ai/search → RestTemplate → Python(8000) /ai/search
 */
@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private RestTemplate restTemplate;

    @Value("${ai.python-url}")
    private String pythonUrl;

    /** AI 搜索（RAG，公开） */
    @GetMapping("/search")
    public Result search(@RequestParam String query) {
        try {
            Map<?, ?> resp = restTemplate.postForObject(
                    pythonUrl + "/ai/search", Map.of("query", query), Map.class);
            return Result.success(resp);
        } catch (Exception e) {
            // Python 服务没启动 / key 无效等情况，给个友好提示
            return Result.error("500", "AI 服务不可用，请先启动 Python 服务（python ai/main.py）");
        }
    }
}
