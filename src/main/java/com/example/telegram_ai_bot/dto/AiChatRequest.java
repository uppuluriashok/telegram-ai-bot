package com.example.telegram_ai_bot.dto;

public class AiChatRequest {

    private String customerId;
    private String message;

    public AiChatRequest() {}

    public AiChatRequest(String customerId, String message) {
        this.customerId = customerId;
        this.message = message;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getMessage() {
        return message;
    }
}
