package com.example.telegram_ai_bot.telegram;

public class TelegramMessage {

    private TelegramChat chat;
    private String text;

    public TelegramChat getChat() {
        return chat;
    }

    public void setChat(TelegramChat chat) {
        this.chat = chat;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
