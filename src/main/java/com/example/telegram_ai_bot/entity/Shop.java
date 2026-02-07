package com.example.telegram_ai_bot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "shop")
public class Shop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long shopId;

    private String shopName;
    private String platform;
    private String botToken;

    @Column(columnDefinition = "TEXT")
    private String systemPrompt;

    public Long getShopId() {
        return shopId;
    }

    public String getBotToken() {
        return botToken;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    public void setBotToken(String botToken) {
        this.botToken = botToken;
    }

    public String getShopName() {
        return shopName;
    }
}
