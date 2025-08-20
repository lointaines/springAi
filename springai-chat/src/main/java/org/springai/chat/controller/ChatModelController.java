package org.springai.chat.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/deepseek/model")
public class ChatModelController {

    private final ChatClient chatClient;
    private final ChatModel chatModel;

//    public ChatDeepSeekController(ChatClient.Builder chatClientBuilder) {
//        this.chatClient = chatClientBuilder.build();
//    }

    public ChatModelController(ChatClient chatClient, ChatModel chatModel) {
        this.chatClient = chatClient;
        this.chatModel = chatModel;
    }

    /**
     * POST /ai/chat
     * Body: { "prompt": "把下面这段话翻译成英文", "text": "你好世界" }
     */
    public record ChatReq(String prompt, String text) {
    }

    @PostMapping("/chatString")
    public String chatString(@RequestBody ChatReq req) {

        return chatModel.call(req.text());
    }

    /**
     * POST /ai/chat
     * Body: { "prompt": "把下面这段话翻译成英文", "text": "你好世界" }
     */
    public record ChatRole(String name, String voice) {
    }

    @PostMapping("/chatPrompt")
    public String chatPrompt(@RequestBody ChatReq req) {
        // prompt 提示词
        Prompt prompt = new Prompt(req.text(), ChatOptions.builder().model("deepseek-chat").build());
        return chatModel.call(prompt).getResult().getOutput().getText();
    }

    @PostMapping("/chatPromptOver")
    public String chatPrompt(@RequestBody ChatRole req) {
        SystemPromptTemplate systemTpl =
                new SystemPromptTemplate("你是一名{role}，回答须{style}。");
        Message systemMsg = systemTpl.createMessage(Map.of("role", "律师", "style", "严谨"));

        // 2. 准备用户问题
        UserMessage userMsg = new UserMessage("邻居养狗扰民怎么办？");
        Prompt prompt = new Prompt(List.of(systemMsg, userMsg));
        return chatModel.call(prompt).getResult().getOutput().getText();
    }

    @PostMapping(value = "/function", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public String function(@RequestBody ChatReq req) {
        ToolCallingChatOptions options = ToolCallingChatOptions.builder()
                .toolNames("addOperation", "multiOperation", "getWeather")   // Bean 名即可
                .build();

        Prompt prompt = new Prompt(req.prompt(), options);

        MessageWindowChatMemory memory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(10)
                .build();
        return ChatClient.builder(chatModel).defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .build()
                .prompt(prompt)
                .user(req.text())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "user-007"))
                .call()
                .content();
    }
}