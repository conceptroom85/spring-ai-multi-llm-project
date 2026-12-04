package com.openai.conceptroom.controller;

import com.openai.conceptroom.dto.ChatRequest;
import com.openai.conceptroom.dto.ChatResponse;
import com.openai.conceptroom.service.ChatService;
import com.openai.conceptroom.service.MessageRolesService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;
    private final MessageRolesService messageRolesService;

    public ChatController(ChatService chatService, MessageRolesService messageRolesService) {
        this.chatService = chatService;
        this.messageRolesService = messageRolesService;
    }

    @GetMapping("/chat")
    public ChatResponse chat(@RequestParam String request) {
        if (request == null || request.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message must not be blank");
        }

        try {
            return chatService.chat(request);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }

    @GetMapping("/checkPolicy")
    public ChatResponse checkPolicy(@RequestParam String request) {
        if (request == null || request.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message must not be blank");
        }

        try {
            // return messageRolesService.checkPolicyWithPromptArguments(request); Method 1
            return messageRolesService.checkPolicyWithPromptNoArguments(request);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }

    @GetMapping("/tech-support")
    public String techSupport(@RequestParam String technology, @RequestParam String level, @RequestParam String points) {
        try {
            return messageRolesService.techSupport(technology, level, points);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }

    @GetMapping("/order-assistance")
    public String orderAssistance(@RequestParam String customerName, @RequestParam String orderId, @RequestParam String customerQuery) {
        try {
            return messageRolesService.orderAIAssistance(customerName, orderId, customerQuery);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }

    @GetMapping("/creditcard-assistance")
    public String creditCardAssistance(@RequestParam String customerName, @RequestParam String customerId, @RequestParam String customerQuery) {
        try {
            return messageRolesService.creditCardAssistance(customerName, customerId, customerQuery);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }
}
