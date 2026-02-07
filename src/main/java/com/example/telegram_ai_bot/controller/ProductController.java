package com.example.telegram_ai_bot.controller;

import org.springframework.web.bind.annotation.*;

import com.example.telegram_ai_bot.entity.Product;
import com.example.telegram_ai_bot.service.ProductService;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        return productService.save(product);
    }
}
