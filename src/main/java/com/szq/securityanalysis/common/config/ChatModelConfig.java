package com.szq.securityanalysis.common.config;

import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author szq
 * @Description TODO
 * @Date 2026/2/11 16:06
 * @Version 1.0.0
 */
@Configuration
@ConfigurationProperties(prefix = "langchain4j.open-ai.chat-model")
@Data
public class ChatModelConfig {

    private String modelName;

    private String apiKey;

    private String baseUrl;

    @Bean
    public OpenAiChatModel getOpenAiChatModel(){
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .baseUrl(baseUrl)
                .build();
    }

}
