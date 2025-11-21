package com.neosoft.getWay_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class FallbackController {

    @GetMapping("/fallback/orders")
    public Mono<String> orderServiceFallback() {
        return Mono.just("Order Service is currently unavailable. Please try again later.");
    }

    @GetMapping("/fallback/products")
    public Mono<String> productServiceFallback() {
        return Mono.just("Product Service is currently unavailable. Please try again later.");
    }

    @GetMapping("/fallback/payments")
    public Mono<String> paymentServiceFallback() {
        return Mono.just("Payment Service is currently unavailable. Please try again later.");
    }
}