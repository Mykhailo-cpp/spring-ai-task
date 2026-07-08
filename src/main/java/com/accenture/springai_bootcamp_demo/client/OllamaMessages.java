package com.accenture.springai_bootcamp_demo.client;

import com.accenture.springai_bootcamp_demo.entity.ChatMessage;
import com.accenture.springai_bootcamp_demo.entity.Role;
import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

public final class OllamaMessages {

    private OllamaMessages() {
    }

    public static List<Message> toSpringMessages(List<ChatMessage> history) {
        List<Message> messages = new ArrayList<>();
        for (ChatMessage chatMessage : history) {
            messages.add(toSpringMessage(chatMessage));
        }
        return messages;
    }

    public static Message toSpringMessage(ChatMessage chatMessage) {
        Role role = chatMessage.getRole();
        String content = chatMessage.getContent();
        return switch (role) {
            case USER -> new UserMessage(content);
            case ASSISTANT -> new AssistantMessage(content);
            case SYSTEM -> new SystemMessage(content);
        };
    }
}
