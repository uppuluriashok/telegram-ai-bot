package com.example.telegram_ai_bot.intent;

public class UserIntent {

    public enum Type {
        GREETING,
        LIST,
        PRODUCT_ONLY,
        PRODUCT_WITH_QUANTITY,
        QUANTITY_ONLY,
        REMOVE,
        TOTAL,
        CHECKOUT, UNKNOWN
    }

    private final Type type;
    private final String productName;
    private final int quantity;

    private UserIntent(Type type, String productName, int quantity) {
        this.type = type;
        this.productName = productName;
        this.quantity = quantity;
    }

    // ===== FACTORY METHODS =====

    public static UserIntent greeting() {
        return new UserIntent(Type.GREETING, null, 0);
    }

    public static UserIntent list() {
        return new UserIntent(Type.LIST, null, 0);
    }

    public static UserIntent productOnly(String productName) {
        return new UserIntent(Type.PRODUCT_ONLY, productName, 0);
    }

    public static UserIntent productWithQuantity(String productName, int quantity) {
        return new UserIntent(Type.PRODUCT_WITH_QUANTITY, productName, quantity);
    }

    public static UserIntent quantityOnly(int quantity) {
        return new UserIntent(Type.QUANTITY_ONLY, null, quantity);
    }

    public static UserIntent remove(String productName, int quantity) {
        return new UserIntent(Type.REMOVE, productName, quantity);
    }

    public static UserIntent total() {
        return new UserIntent(Type.TOTAL, null, 0);
    }

    public static UserIntent unknown() {
        return new UserIntent(Type.UNKNOWN, null, 0);
    }

    // ===== GETTERS =====

    public Type getType() {
        return type;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }
}
