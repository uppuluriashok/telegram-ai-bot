package com.example.telegram_ai_bot.intent;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
@Component
public class IntentDetector {

    private static final Pattern PRODUCT_QTY =
            Pattern.compile("([a-zA-Z ]+)\\s+(\\d+)");

    private static final Pattern ONLY_QTY =
            Pattern.compile("(i want|add)?\\s*(\\d+)");

    private static final Pattern REMOVE_QTY =
            Pattern.compile("remove\\s+([a-zA-Z ]+)?\\s*(\\d+)?");

    public UserIntent detect(String message) {

        message = message.toLowerCase().trim();

        // ===== GREETING =====
        if (message.matches("hi|hello|hey")) {
            return UserIntent.greeting();
        }

        // ===== LIST / STOCK =====
        if (message.equals("list") || message.equals("stock")) {
            return UserIntent.list();
        }

        // ===== TOTAL =====
        if (message.equals("total") || message.equals("cart")) {
            return UserIntent.total();
        }

        // ===== REMOVE =====
        if (message.startsWith("remove")) {
            Matcher m = REMOVE_QTY.matcher(message);
            if (m.matches()) {
                String product = m.group(1);
                String qty = m.group(2);

                int quantity = qty == null ? 0 : Integer.parseInt(qty);
                return UserIntent.remove(
                        product == null ? "" : product.trim(),
                        quantity
                );
            }
        }

        // ===== PRODUCT + QTY (rice 2) =====
        Matcher pq = PRODUCT_QTY.matcher(message);
        if (pq.matches()) {
            return UserIntent.productWithQuantity(
                    pq.group(1).trim(),
                    Integer.parseInt(pq.group(2))
            );
        }

        // ===== ONLY QTY (2 / i want 2 / add 2) =====
        Matcher q = ONLY_QTY.matcher(message);
        if (q.matches()) {
            return UserIntent.quantityOnly(
                    Integer.parseInt(q.group(2))
            );
        }

        // ===== PRODUCT ONLY =====
        if (message.matches("[a-zA-Z ]+")) {
            return UserIntent.productOnly(message.trim());
        }

        return UserIntent.unknown();
    }
}
