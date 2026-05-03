package com.scoreline.controller;

import com.scoreline.dto.ChatRequest;
import com.scoreline.dto.Result;
import com.scoreline.service.AiChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private static final Logger log = LoggerFactory.getLogger(AiChatController.class);
    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody ChatRequest request) {
        log.info("========== 收到AI聊天请求 ==========");
        log.info("用户消息: {}", request.getMessage());
        log.info("用户信息 - 区: {}, 分数: {}, 初中: {}, 年份: {}",
                request.getDistrictName(), request.getScore(), request.getJuniorHighName(), request.getYear());

        String response = aiChatService.chatWithApiCalls(request);

        log.info("========== AI响应已返回 ==========");
        return Result.success(response);
    }
}