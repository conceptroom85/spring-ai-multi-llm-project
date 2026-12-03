package com.openai.conceptroom.service;

import com.openai.conceptroom.dto.ChatRequest;
import com.openai.conceptroom.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public ChatResponse chat(String message) {

        String answer = chatClient
                // All type message roles (User, System, Assistant, Prompt) can be passed here.
                .prompt()
                .user(message)
                .call()
                .content();

        return new ChatResponse("default", answer);
    }

}
