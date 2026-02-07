package com.example.telegram_ai_bot.controller;

import com.example.telegram_ai_bot.entity.Product;
import com.example.telegram_ai_bot.intent.IntentDetector;
import com.example.telegram_ai_bot.intent.UserIntent;
import com.example.telegram_ai_bot.session.ChatSession;
import com.example.telegram_ai_bot.session.SessionStore;
import com.example.telegram_ai_bot.service.ProductService;
import com.example.telegram_ai_bot.telegram.TelegramSender;
import com.example.telegram_ai_bot.telegram.TelegramUpdate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/telegram")
public class TelegramWebhookController {

    private final ProductService productService;
    private final IntentDetector intentDetector;
    private final SessionStore sessionStore;
    private final TelegramSender telegramSender;

    public TelegramWebhookController(
            ProductService productService,
            IntentDetector intentDetector,
            SessionStore sessionStore,
            TelegramSender telegramSender) {

        this.productService = productService;
        this.intentDetector = intentDetector;
        this.sessionStore = sessionStore;
        this.telegramSender = telegramSender;
    }

    @PostMapping("/webhook/{botToken}")
    public String onMessage(
            @PathVariable String botToken,
            @RequestBody TelegramUpdate update) {

        if (update.getMessage() == null || update.getMessage().getText() == null) {
            return "OK";
        }

        Long chatId = update.getMessage().getChat().getId();
        String message = update.getMessage().getText().trim().toLowerCase();

        ChatSession session = sessionStore.getSession(chatId);
        UserIntent intent = intentDetector.detect(message);

        String response;

        switch (intent.getType()) {

            case GREETING:
                response = "👋 Hi! Welcome to MyShop 🛒\nType *list* to see products";
                break;

            case LIST:
                response = productService.listWithStock();
                if (response == null || response.isBlank()) {
                    response = "📦 No products available right now";
                }
                break;

            case PRODUCT_ONLY: {
                Product p = productService.findByName(intent.getProductName());
                if (p == null) {
                    response = "❌ Product not found";
                    break;
                }

                session.setLastProduct(p.getName().toLowerCase());

                response = p.getName() + " is ₹" + p.getPrice()
                        + "\nStock: " + p.getStock()
                        + "\nHow many would you like?";
                break;
            }

            case PRODUCT_WITH_QUANTITY:
                response = addToCart(
                        intent.getProductName(),
                        intent.getQuantity(),
                        session
                );
                break;

            case QUANTITY_ONLY:
                if (session.getLastProduct() == null) {
                    response = "❗ Please mention product name first";
                } else {
                    response = addToCart(
                            session.getLastProduct(),
                            intent.getQuantity(),
                            session
                    );
                }
                break;

            case REMOVE:
                response = removeFromCart(
                        intent.getProductName(),
                        intent.getQuantity(),
                        session
                );
                break;

            case TOTAL:
                response = buildCartSummary(session);
                break;

            default:
                response = "🤔 Try: list | rice | rice 2 | remove rice 1 | total";
        }

        // 🚨 ABSOLUTE SAFETY NET (prevents Telegram 400 error)
        if (response == null || response.trim().isEmpty()) {
            response = "⚠️ I couldn't process that. Please try again.";
        }

        telegramSender.sendMessage(chatId, response);
        return "OK";
    }

    // ================= HELPER METHODS =================

    private String addToCart(String productName, int qty, ChatSession session) {

        if (qty <= 0) {
            return "❌ Quantity must be greater than 0";
        }

        productName = productName.toLowerCase();
        Product p = productService.findByName(productName);

        if (p == null) {
            return "❌ Product not found";
        }

        if (p.getStock() < qty) {
            return "⚠️ Only " + p.getStock() + " available";
        }

        session.addToCart(productName, qty);

        p.setStock(p.getStock() - qty);
        productService.save(p);

        return buildCartSummary(session);
    }

    private String removeFromCart(String productName, int qty, ChatSession session) {

        if (productName == null || productName.isBlank()) {
            return "❗ Please specify a product to remove";
        }

        productName = productName.toLowerCase();
        Integer currentQty = session.getCart().get(productName);

        if (currentQty == null) {
            return "❌ Item not found in cart";
        }

        // If quantity not mentioned → remove all
        if (qty <= 0) {
            qty = currentQty;
        }

        if (qty > currentQty) {
            return "❌ You only have " + currentQty + " in cart";
        }

        int newQty = currentQty - qty;

        if (newQty == 0) {
            session.getCart().remove(productName);
        } else {
            session.getCart().put(productName, newQty);
        }

        Product p = productService.findByName(productName);
        if (p != null) {
            p.setStock(p.getStock() + qty);
            productService.save(p);
        }

        return "🗑️ Removed " + qty + " " + productName + "\n\n"
                + buildCartSummary(session);
    }

    private String buildCartSummary(ChatSession session) {

        if (session.getCart().isEmpty()) {
            return "🛒 Cart is empty";
        }

        StringBuilder sb = new StringBuilder("🧾 Cart Summary:\n");
        double total = 0;

        for (var entry : session.getCart().entrySet()) {
            Product p = productService.findByName(entry.getKey());
            if (p == null) continue;

            double cost = p.getPrice() * entry.getValue();
            total += cost;

            sb.append(p.getName())
                    .append(" x ").append(entry.getValue())
                    .append(" = ₹").append(cost)
                    .append("\n");
        }

        sb.append("-----------------\nTotal = ₹").append(total);
        return sb.toString();
    }
}
