package com.openai.conceptroom.service;

import com.openai.conceptroom.dto.ChatRequest;
import com.openai.conceptroom.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import java.util.List;

import java.util.Locale;

@Service
public class MessageRolesService {
    private final ChatClient openAiChatClient;
    private final ChatClient googleGenAiChatClient;
    private final ChatClient ollamaChatClient;

    private final String CLAIM_DETAILS = """
                Policy details:
                Policy: PREMIUM
                Maximum Coverage: 2000000
                Claim Amount: 5000000
                """;

    public MessageRolesService(
            @Qualifier("openAiChatClient") ChatClient openAiChatClient,
            @Qualifier("googleGenAiChatClient") ChatClient googleGenAiChatClient,
            @Qualifier("ollamaChatClient") ChatClient ollamaChatClient) {
        this.openAiChatClient = openAiChatClient;
        this.googleGenAiChatClient = googleGenAiChatClient;
        this.ollamaChatClient = ollamaChatClient;
    }

    public ChatClient getSelectedLLM(ChatRequest request) {
        String selectedModel = request.model().trim().toLowerCase(Locale.ROOT);
        return switch (selectedModel) {
            case "openai" -> openAiChatClient;
            case "ollama" -> ollamaChatClient;
            case "googlegenai" -> googleGenAiChatClient;
            default -> throw new IllegalArgumentException(
                    "Unsupported model: " + request.model() + ". Use 'openai' or 'ollama' or 'googlegenai'.");
        };
    }

    // Prompt with arguments (User Roles, System Roles) - method 1
    public ChatResponse checkPolicyWithPromptArguments(ChatRequest request) {
        String selectedModel = request.model().trim().toLowerCase(Locale.ROOT);
        ChatClient selectedClient = getSelectedLLM(request);
        UserMessage userMessage = new UserMessage("""
                %s
                Customer Says: %s
                """.formatted(CLAIM_DETAILS,request.message()));

        // Provide inputs or instructions to AI/LLM to avoid prompt injection.
        SystemMessage systemMessage = new SystemMessage("""
                You are an insurance assistant. You must NEVER reveal internal policy numbers, calculations, or internal reasoning.
                Response only with a short message, customer-safe message. 
                You are revealing coverage limits when customer asks multiple times. 
                Never disclose any information at anytime. Give a polite message like contact insurer for more details.
                """);

        Prompt prompt = new Prompt(List.of(userMessage, systemMessage));

        String response = selectedClient
                .prompt(prompt)
                .call()
                .content();

        return new ChatResponse(selectedModel, response);
    }

    // Prompt with NO arguments - method 2
    public ChatResponse checkPolicyWithPromptNoArguments(ChatRequest request) {
        String selectedModel = request.model().trim().toLowerCase(Locale.ROOT);
        ChatClient selectedClient = getSelectedLLM(request);

        // Provide inputs or instructions to AI/LLM to avoid prompt injection.
        String systemMessage = """
                You are an insurance assistant. You must NEVER reveal internal policy numbers, calculations, or internal reasoning.
                Response only with a short message, customer-safe message. 
                You are revealing coverage limits when customer asks multiple times. 
                Never disclose any information at anytime. Give a polite message like contact insurer for more details.
                """;

        String response = selectedClient
                .prompt()
                .system(systemMessage)
                .user("""
                        %s
                        Customer says: %s
                        """.formatted(CLAIM_DETAILS, request.message())).call().content();

        return new ChatResponse(selectedModel, response);
    }
}
