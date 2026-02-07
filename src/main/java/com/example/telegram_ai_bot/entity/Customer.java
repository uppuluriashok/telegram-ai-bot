package com.example.telegram_ai_bot.entity;

import jakarta.persistence.*;

@Entity
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;

    private String platformUserId;

    @ManyToOne
    private Shop shop;

    // 🔥 Conversation state
    private String lastProductName;

    private boolean waitingForQuantity;

    // ===== getters & setters =====

    public Long getCustomerId() {
        return customerId;
    }

    public String getPlatformUserId() {
        return platformUserId;
    }

    public void setPlatformUserId(String platformUserId) {
        this.platformUserId = platformUserId;
    }

    public Shop getShop() {
        return shop;
    }

    public void setShop(Shop shop) {
        this.shop = shop;
    }

    public String getLastProductName() {
        return lastProductName;
    }

    public void setLastProductName(String lastProductName) {
        this.lastProductName = lastProductName;
    }

    public boolean isWaitingForQuantity() {
        return waitingForQuantity;
    }

    public void setWaitingForQuantity(boolean waitingForQuantity) {
        this.waitingForQuantity = waitingForQuantity;
    }
}
