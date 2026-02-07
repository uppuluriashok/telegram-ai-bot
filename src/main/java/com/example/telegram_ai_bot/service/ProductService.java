package com.example.telegram_ai_bot.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.telegram_ai_bot.entity.Product;
import com.example.telegram_ai_bot.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product findByName(String name) {
        return productRepository
                .findByNameIgnoreCase(name)
                .orElse(null);
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }
    public boolean reduceStock(String productName, int qty) {
        Product p = findByName(productName);
        if (p == null || p.getStock() < qty) return false;

        p.setStock(p.getStock() - qty);
        save(p);
        return true;
    }

    public void restoreStock(String productName, int qty) {
        Product p = findByName(productName);
        if (p == null) return;

        p.setStock(p.getStock() + qty);
        save(p);
    }

    public String listWithStock( String productName, int qty) {
        String result = listWithStock();
        return result;
    }

    public String listWithStock() {
        return "";
    }
}
