package com.example.telegram_ai_bot.intent;

/**
 * All supported user intents in Telegram chat
 */
public enum IntentType {

    // User says: hi, hello, hey
    GREETING,

    // User says: list, stock, show products
    LIST_PRODUCTS,

    // User says only product name: "rice"
    PRODUCT_ONLY,

    // User says product + quantity: "rice 2"
    PRODUCT_WITH_QUANTITY,

    // User says only quantity: "2"
    QUANTITY_ONLY,

    // User says: remove rice 2
    REMOVE_PRODUCT,

    // User says: total, cart, summary
    TOTAL
}
