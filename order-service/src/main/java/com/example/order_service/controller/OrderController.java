package com.example.order_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final ProductServiceClient productServiceClient;

    public OrderController(ProductServiceClient productServiceClient) {
        this.productServiceClient = productServiceClient;
    }

    @GetMapping("/{orderId}/product/{productId}")
    public String getOrderDetails(@PathVariable String orderId, @PathVariable String productId) {
        String productDetails = productServiceClient.getProduct(productId);
        return "Order ID: " + orderId + ", Details: [" + productDetails + "]";
    }
}
