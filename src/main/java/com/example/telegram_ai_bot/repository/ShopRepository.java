package com.example.telegram_ai_bot.repository;

import com.example.telegram_ai_bot.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopRepository extends JpaRepository<Shop, Long> {
    Optional<Shop> findByBotToken(String botToken);
}
