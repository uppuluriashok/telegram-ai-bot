package com.example.telegram_ai_bot.service;

import com.example.telegram_ai_bot.entity.Customer;
import com.example.telegram_ai_bot.intent.*;
import com.example.telegram_ai_bot.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.util.HashMap;
import java.util.Map;


@Service
public class TelegramService {

    private final CustomerRepository customerRepository;
    private final IntentDetector intentDetector;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${telegram.bot.token}")
    private String botToken;

    public TelegramService(CustomerRepository customerRepository,
                           IntentDetector intentDetector) {
        this.customerRepository = customerRepository;
        this.intentDetector = intentDetector;
    }

    // ✅ ENTRY POINT
    public void handleUserMessage(Long chatId, Customer customer, String message) {

        UserIntent intent = intentDetector.detect(message);
        String reply;

        switch (intent.getType()) {

            case PRODUCT_ONLY:
                customer.setLastProductName(intent.getProductName());
                customer.setWaitingForQuantity(true);
                customerRepository.save(customer);
                reply = "How many units of " + intent.getProductName() + "?";
                break;

            case QUANTITY_ONLY:
                if (!customer.isWaitingForQuantity() || customer.getLastProductName() == null) {
                    reply = "Please tell me the product name first 🙂";
                    break;
                }
                addToCart(customer, customer.getLastProductName(), intent.getQuantity());
                customer.setWaitingForQuantity(false);
                customerRepository.save(customer);
                reply = "Added to cart ✅";
                break;

            case PRODUCT_WITH_QUANTITY:
                addToCart(customer, intent.getProductName(), intent.getQuantity());
                customer.setLastProductName(intent.getProductName());
                customer.setWaitingForQuantity(false);
                customerRepository.save(customer);
                reply = "Added to cart ✅";
                break;

            case TOTAL:
                reply = showTotal(customer);
                break;

            case CHECKOUT:
                checkout(customer);
                clearContext(customer);
                customerRepository.save(customer);
                reply = "Order placed successfully 🎉";
                break;

            default:
                reply = "Sorry, I didn't understand. Try: rice 2";
        }

        // ✅ THIS IS THE MOST IMPORTANT LINE
        sendMessage(chatId, reply);
    }

    // ================= TELEGRAM API =================

//    private void sendMessage(Long chatId, String text) {
//
//        String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";
//
//        String payload = """
//        {
//          "chat_id": %d,
//          "text": "%s"
//        }
//        """.formatted(chatId, text.replace("\"", "\\\""));
//
//        restTemplate.postForObject(url, payload, String.class);
//    }
private void sendMessage(Long chatId, String text) {

    String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    Map<String, Object> body = new HashMap<>();
    body.put("chat_id", chatId);
    body.put("text", text);

    HttpEntity<Map<String, Object>> request =
            new HttpEntity<>(body, headers);

    restTemplate.postForObject(url, request, String.class);
}


    // ================= BUSINESS LOGIC =================

    private void addToCart(Customer customer, String product, int quantity) {
        // your cart logic
    }

    private String showTotal(Customer customer) {
        return "Your total is ₹XXX";
    }

    private void checkout(Customer customer) {
        // order creation logic
    }

    private void clearContext(Customer customer) {
        customer.setLastProductName(null);
        customer.setWaitingForQuantity(false);
    }
}
