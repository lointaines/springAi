package org.springai.alibaba.controller;

import com.alibaba.cloud.ai.dashscope.api.DashScopeImageApi;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageModel;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import org.apache.http.HttpHeaders;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.InputStream;
import java.net.URI;
import java.net.URL;

@RestController
@RequestMapping("/alibaba")
public class ImageController {

    private final DashScopeImageModel dashScopeImageModel;

    public ImageController(DashScopeImageModel dashScopeImageModel) {
        this.dashScopeImageModel = dashScopeImageModel;
    }


    /**
     * GET /ai/chat?msg=你好
     */
    @SneakyThrows
    @GetMapping("/image")
    public void image(@RequestParam(value = "msg", defaultValue = "杰出的银河系画作") String message,
                      HttpServletResponse response) {
        DashScopeImageOptions imageOptions = DashScopeImageOptions.builder()
                .withModel(DashScopeImageApi.DEFAULT_IMAGE_MODEL)
                .withN(1)
                .withHeight(1024)
                .withWidth(1024)
                .build();
        // 同步调用，返回纯文本
        ImagePrompt prompt = new ImagePrompt(message, imageOptions);
        ImageResponse imageResponse = dashScopeImageModel.call(prompt);
        String imageUrl = imageResponse.getResult().getOutput().getUrl();
        URL url = URI.create(imageUrl).toURL();
        try (InputStream inputStream = url.openStream()) {
            response.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE);
            response.getOutputStream().write(inputStream.readAllBytes());
            response.getOutputStream().flush();
        }
    }
}