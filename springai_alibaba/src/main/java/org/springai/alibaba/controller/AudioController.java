package org.springai.alibaba.controller;

import com.alibaba.cloud.ai.dashscope.audio.DashScopeSpeechSynthesisModel;
import com.alibaba.cloud.ai.dashscope.audio.DashScopeSpeechSynthesisOptions;
import com.alibaba.cloud.ai.dashscope.audio.synthesis.SpeechSynthesisOutput;
import com.alibaba.cloud.ai.dashscope.audio.synthesis.SpeechSynthesisPrompt;
import com.alibaba.cloud.ai.dashscope.audio.synthesis.SpeechSynthesisResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Random;

@RestController
@RequestMapping("/alibaba")
public class AudioController {
    private static final String PATH = "src/main/resources/audio/";

    private final DashScopeSpeechSynthesisModel dashScopeSpeechSynthesisModel;

    public AudioController(DashScopeSpeechSynthesisModel dashScopeSpeechSynthesisModel) {
        this.dashScopeSpeechSynthesisModel = dashScopeSpeechSynthesisModel;
    }


    /**
     * GET /ai/chat?msg=你好
     */
    @GetMapping("/tts")
    public void image(@RequestParam(value = "msg", defaultValue = "杰出的银河系画作，杰出的银河系画作，杰出的银河系画作") String message,
                      HttpServletResponse response) {
        DashScopeSpeechSynthesisOptions imageOptions = DashScopeSpeechSynthesisOptions.builder()
                .withModel("cosyvoice-v2")
                .withVoice("longhua_v2")
                .build();
        // 同步调用，返回纯文本
        SpeechSynthesisPrompt prompt = new SpeechSynthesisPrompt(message, imageOptions);
        SpeechSynthesisResponse speechSynthesisResponse = dashScopeSpeechSynthesisModel.call(prompt);
        SpeechSynthesisOutput output = speechSynthesisResponse.getResult().getOutput();
        ByteBuffer audio = output.getAudio();
        Random random = new Random();
        File file = new File(PATH + "/output" + random.nextInt() + ".mp3");
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            outputStream.write(audio.array());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}