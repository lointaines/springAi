package com.springai.hello;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class SpringAiHelloDemoApplication {
    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(SpringAiHelloDemoApplication.class, args);
        System.out.println(">>> api-key = " + ctx.getEnvironment().getProperty("spring.ai.openai.api-key"));
    }
}
