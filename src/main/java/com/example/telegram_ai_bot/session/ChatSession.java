package com.example.telegram_ai_bot.session;

import java.util.HashMap;
import java.util.Map;

public class ChatSession {

    private String lastProduct;
    private final Map<String, Integer> cart = new HashMap<>();

    public String getLastProduct() {
        return lastProduct;
    }

    public void setLastProduct(String lastProduct) {
        this.lastProduct = lastProduct;
    }

    public Map<String, Integer> getCart() {
        return cart;
    }

    public void addToCart(String product, int qty) {
        cart.put(product, cart.getOrDefault(product, 0) + qty);
    }

    public void removeFromCart(String product, int qty) {
        if (!cart.containsKey(product)) return;

        int current = cart.get(product) - qty;
        if (current <= 0) {
            cart.remove(product);
        } else {
            cart.put(product, current);
        }
    }

    public boolean isCartEmpty() {
        return cart.isEmpty();
    }
}
