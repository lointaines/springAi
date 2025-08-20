package com.springai.hello.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/deepseek")
public class ChatDeepSeekController {

    private final ChatModel chatModel;

    public ChatDeepSeekController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * GET /ai/chat?msg=你好
     */
    @GetMapping("/chat")
    public String chat(@RequestParam("msg") String message) {
        // 同步调用，返回纯文本
        return chatModel.call(message);
    }

    /**
     * POST /ai/chat
     * Body: { "prompt": "把下面这段话翻译成英文", "text": "你好世界" }
     */
    record ChatReq(String prompt, String text) {
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatReq req) {
        return chatModel.call(req.prompt() + "\n" + req.text());
    }
}