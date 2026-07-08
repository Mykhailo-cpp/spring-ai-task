package com.accenture.springai_bootcamp_demo.client;

import com.accenture.springai_bootcamp_demo.config.ChatProperties;
import com.accenture.springai_bootcamp_demo.entity.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;


@Slf4j
@Component
public class OllamaChatClient {
    private final ChatClient chatClient;
    private final ChatProperties properties;

    public OllamaChatClient(ChatClient.Builder chatClientBuilder, ChatProperties properties) {
        this.properties = properties;
        this.chatClient = chatClientBuilder
                .defaultSystem(properties.systemPrompt())
                .build();
    }

    public String complete(List<ChatMessage> history) {
        String reply = call(history);
        return extractContent(reply);
    }

    private String call(List<ChatMessage> history) {
        try {
            ChatClient.ChatClientRequestSpec request = chatClient.prompt()
                    .messages(OllamaMessages.toSpringMessages(history));

            return request.call().content();
        } catch (OllamaException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            log.error("Ollama request failed", ex);
            throw new OllamaException("Failed to reach Ollama: " + ex.getMessage(), ex);
        }
    }

    private String extractContent(String content) {
        if (!StringUtils.hasText(content)) {
            throw new OllamaException("Ollama returned an empty response");
        }
        return content.trim();
    }
}
