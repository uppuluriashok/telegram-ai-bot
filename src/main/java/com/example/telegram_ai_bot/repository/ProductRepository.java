package com.example.telegram_ai_bot.repository;

import java.util.List;
import java.util.Optional;

import com.example.telegram_ai_bot.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.telegram_ai_bot.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByNameIgnoreCase(String name);

    List<Product> findByShop(Shop shop);
}
