package org.springai.chat.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/deepseek/client")
public class ChatDeepSeekController {

    private final ChatClient chatClient;

//    public ChatDeepSeekController(ChatClient.Builder chatClientBuilder) {
//        this.chatClient = chatClientBuilder.build();
//    }

    public ChatDeepSeekController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * POST /ai/chat
     * Body: { "prompt": "把下面这段话翻译成英文", "text": "你好世界" }
     */
    public record ChatReq(String prompt, String text) {
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatReq req) {
        // prompt 提示词
        return chatClient.prompt()
                .user(req.text())
                .call()
                .content();
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamPost(@RequestBody ChatReq req) {
        return chatClient.prompt(req.prompt())
                .user(req.text())
                .stream()
                .content()
                .map(chunk -> ServerSentEvent.builder(chunk).build());
    }

    @GetMapping(value = "/stream", produces = "text/html;charset=UTF-8")
    public Flux<String> streamGet(@RequestParam String req) {
        return chatClient.prompt()
                .user(req)
                .stream()
                .content();
    }
}