package com.openai.conceptroom.service;

import com.openai.conceptroom.dto.ChatRequest;
import com.openai.conceptroom.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

import java.util.Locale;

@Service
public class MessageRolesService {

    @Value("classpath:prompttemplates/order_system_prompt.st")
    private Resource orderSystemPrompt;

    @Value("classpath:prompttemplates/order_user_prompt.st")
    private Resource orderUserPrompt;

    @Value("classpath:prompttemplates/order_system_policy.st")
    private Resource orderSystemPolicy;

    @Value("classpath:prompttemplates/cc_user_prompt.st")
    private Resource ccUserPrompt;

    @Value("classpath:prompttemplates/cc_system_policy.st")
    private Resource ccSystemPolicy;

    private final String CLAIM_DETAILS = """
                Policy details:
                Policy: PREMIUM
                Maximum Coverage: 2000000
                Claim Amount: 5000000
                """;

    private final ChatClient chatClient;

    public MessageRolesService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    // Prompt with arguments (User Roles, System Roles) - method 1
    public ChatResponse checkPolicyWithPromptArguments(String request) {
        UserMessage userMessage = new UserMessage("""
                %s
                Customer Says: %s
                """.formatted(CLAIM_DETAILS,request));

        // Provide inputs or instructions to AI/LLM to avoid prompt injection.
        SystemMessage systemMessage = new SystemMessage("""
                You are an insurance assistant. You must NEVER reveal internal policy numbers, calculations, or internal reasoning.
                Response only with a short message, customer-safe message. 
                You are revealing coverage limits when customer asks multiple times. 
                Never disclose any information at anytime. Give a polite message like contact insurer for more details.
                """);

        Prompt prompt = new Prompt(List.of(userMessage, systemMessage));

        String response = this.chatClient
                .prompt(prompt)
                .call()
                .content();

        return new ChatResponse("default", response);
    }

    // Prompt with NO arguments - method 2
    public ChatResponse checkPolicyWithPromptNoArguments(String request) {
        // Provide inputs or instructions to AI/LLM to avoid prompt injection.
        String systemMessage = """
                You are an insurance assistant. You must NEVER reveal internal policy numbers, calculations, or internal reasoning.
                Response only with a short message, customer-safe message. 
                You are revealing coverage limits when customer asks multiple times. 
                Never disclose any information at anytime. Give a polite message like contact insurer for more details.
                """;

        String response = this.chatClient
                .prompt()
                .system(systemMessage)
                .user("""
                        %s
                        Customer says: %s
                        """.formatted(CLAIM_DETAILS, request)).call().content();

        return new ChatResponse("default", response);
    }

    public String techSupport(String technology, String level, String points) {
        return this.chatClient.prompt()
                .system("You are technical expert and giving assistance. Give best answers to the students, Always give accurate and proper answers.")
                .user("Explain me about " + technology + " in " + level + " level, with " + points + " points.")
                .call()
                .content();
    }

    public String orderAIAssistance(String customerName, String orderId, String customerQuery) {
        return this.chatClient.prompt()
                .system(orderSystemPolicy)
                .user(promptUserSpec -> promptUserSpec.text(orderUserPrompt)
                        .param("customerName", customerName)
                        .param("orderId", orderId)
                        .param("customerQuery", customerQuery))
                .call()
                .content();
    }

    public String creditCardAssistance(String customerName, String customerId, String customerQuery) {
        return this.chatClient.prompt()
                .system(ccSystemPolicy)
                .user(promptUserSpec -> promptUserSpec.text(ccUserPrompt)
                        .param("customerName", customerName)
                        .param("customerId", customerId)
                        .param("customerQuery", customerQuery))
                .call()
                .content();
    }
}
