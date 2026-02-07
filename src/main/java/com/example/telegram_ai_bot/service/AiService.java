package com.example.telegram_ai_bot.service;

import com.example.telegram_ai_bot.entity.Customer;
import com.example.telegram_ai_bot.entity.Product;
import com.example.telegram_ai_bot.entity.Shop;
import com.example.telegram_ai_bot.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private static final String GROQ_API_URL =
            "https://api.groq.com/openai/v1/chat/completions";

    private final RestTemplate restTemplate;
    private final ProductRepository productRepository;
    @Value("${groq.api.key}")
    private String groqApiKey;
    public AiService(RestTemplate restTemplate,
                     ProductRepository productRepository) {
        this.restTemplate = restTemplate;
        this.productRepository = productRepository;
    }

    @PostConstruct
    public void verifyKeyLoaded() {
        System.out.println("✅ Groq API key loaded: " + (groqApiKey != null));
    }

    // 🔹 Used ONLY for UNKNOWN intent
    public String chatWithShopContext(Shop shop, String userMessage) {
        System.out.println("🤖 GROQ AI CALLED with message: " + userMessage);

        List<Product> products = productRepository.findByShop(shop);

        StringBuilder systemPrompt = new StringBuilder(
                shop.getSystemPrompt() != null
                        ? shop.getSystemPrompt()
                        : "You are a helpful shop assistant."
        );

        if (!products.isEmpty()) {
            systemPrompt.append("\n\nAvailable products:\n");
            for (Product p : products) {
                systemPrompt.append("- ")
                        .append(p.getName())
                        .append(" ₹").append(p.getPrice())
                        .append(" (Stock: ").append(p.getStock()).append(")\n");
            }
        }

        Map<String, Object> body = new HashMap<>();
        body.put("model", "llama-3.3-70b-versatile");
        body.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt.toString()),
                Map.of("role", "user", "content", userMessage)
        ));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(groqApiKey);
        try {
            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            GROQ_API_URL,
                            new HttpEntity<>(body, headers),
                            Map.class
                    );

            Map choice = (Map) ((List<?>) response.getBody()
                    .get("choices")).get(0);

            return ((Map) choice.get("message")).get("content").toString();

        } catch (Exception e) {
            return "AI service is temporarily unavailable.";
        }
    }

    // 🔹 Intent-based response
    public String listProducts(Shop shop) {
        List<Product> products = productRepository.findByShop(shop);

        if (products.isEmpty()) {
            return "No products available right now.";
        }

        StringBuilder sb = new StringBuilder("🛒 Products:\n");
        for (Product p : products) {
            sb.append("- ")
                    .append(p.getName())
                    .append(" ₹").append(p.getPrice())
                    .append("\n");
        }
        return sb.toString();
    }

//    public String handleQuantityOnly(
//            Shop shop,
//            Customer customer,
//            String message
//    ) {
//        if (customer.getLastProduct() == null) {
//            return "Please tell me the product name 🙂";
//        }
//
//        int qty = extractQty(message);
//
//        if (qty <= 0) {
//            return "Please tell a valid quantity 🙂";
//        }
//
//        Product product = productRepository
//                .findByShop(shop)
//                .stream()
//                .filter(p -> p.getName()
//                        .equalsIgnoreCase(customer.getLastProduct()))
//                .findFirst()
//                .orElse(null);
//
//        if (product == null) {
//            return "Product not found.";
//        }
//
//        double total = qty * product.getPrice();
//
//        customer.setPendingQty(qty);
//
//        return "✅ " + qty + " kg " + product.getName()
//                + " will cost ₹" + total;
//    }
public String handleQuantityOnly(Shop shop, Customer customer, String message) {

    if (!customer.isWaitingForQuantity() ||
            customer.getLastProductName() == null) {

        return "Please tell me the product name 🙂";
    }

    int quantity = extractNumber(message);

    Product product = productRepository
            .findByShop(shop)
            .stream()
            .filter(p -> p.getName().equalsIgnoreCase(
                    customer.getLastProductName()))
            .findFirst()
            .orElse(null);

    if (product == null) {
        return "Product not found.";
    }

    // ✅ reset state
    customer.setWaitingForQuantity(false);

    double total = quantity * product.getPrice();

    return "🧾 Order summary:\n" +
            product.getName() + " x " + quantity + "\n" +
            "Total: ₹" + total;
}

    private int extractNumber(String text) {
        return Integer.parseInt(text.replaceAll("\\D+", ""));
    }


    private int extractQty(String text) {
        try {
            return Integer.parseInt(text.replaceAll("\\D+", ""));
        } catch (Exception e) {
            return -1;
        }
    }


//    public String answerPrice(Shop shop, String message, Customer customer) {
//        List<Product> products = productRepository.findByShop(shop);
//
//        for (Product p : products) {
//            if (message.toLowerCase().contains(p.getName().toLowerCase())) {
//                return p.getName() + " price is ₹" + p.getPrice();
//            }
//        }
//        return "Please mention the product name.";
//    }
public String answerPrice(Shop shop, String message, Customer customer) {

    List<Product> products = productRepository.findByShop(shop);

    for (Product p : products) {
        if (message.toLowerCase().contains(p.getName().toLowerCase())) {

            // ✅ remember context
            customer.setLastProductName(p.getName());
            customer.setWaitingForQuantity(true);

            return p.getName() + " is available for ₹" + p.getPrice() +
                    ". We have " + p.getStock() +
                    " in stock. How many would you like to buy?";
        }
    }

    return "Please mention the product name.";
}


    // 🔹 Telegram reply
    public void sendTelegramMessage(Long chatId, String text, String botToken) {
        String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";
        restTemplate.postForEntity(url,
                Map.of("chat_id", chatId, "text", text),
                String.class);
    }
}
