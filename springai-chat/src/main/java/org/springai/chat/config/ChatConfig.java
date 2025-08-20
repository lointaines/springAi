package org.springai.chat.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class ChatConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.defaultSystem("你是chatgpt，你的名字是hello").build();
    }

    public record AddOper(int a, int b) {
    }

    public record MultiOper(int a, int b) {
    }

    public record Weather(String city) {
    }

    @Bean
    @Description("加法运算")
    public Function<AddOper, Integer> addOperation() {
        System.out.println("加法");
        return res -> res.a() + res.b();
    }

    @Bean
    @Description("乘法运算")
    public Function<MultiOper, Integer> multiOperation() {
        System.out.println("乘法");
        return res -> res.a() * res.b();
    }

    @Bean
    @Description("获取城市天气")
    public Function<Weather, String> getWeather() {
        System.out.println("天气");
        return res -> "36.5";
    }
}
