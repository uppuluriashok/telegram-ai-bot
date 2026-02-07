package com.example.telegram_ai_bot.telegram;

public class TelegramUpdate {
    private TelegramMessage message;

    public TelegramMessage getMessage() {
        return message;
    }

    public void setMessage(TelegramMessage message) {
        this.message = message;
    }
}
