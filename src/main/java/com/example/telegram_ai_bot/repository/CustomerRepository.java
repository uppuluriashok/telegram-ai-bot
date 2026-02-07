package com.example.telegram_ai_bot.repository;

import com.example.telegram_ai_bot.entity.Customer;
import com.example.telegram_ai_bot.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByPlatformUserIdAndShop(
            String platformUserId,
            Shop shop
    );
}
