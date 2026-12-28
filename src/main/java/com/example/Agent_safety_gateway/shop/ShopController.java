package com.example.Agent_safety_gateway.shop;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ShopController {

    private final ShopService shop;

    public ShopController(ShopService shop) {
        this.shop = shop;
    }

    @GetMapping("/orders/{id}")
    public CustomerOrder getOrder(@PathVariable("id") Long id) {
        return shop.getOrder(id);
    }

    @PostMapping("/refunds")
    @ResponseStatus(HttpStatus.CREATED)
    public Refund createRefund(@Valid @RequestBody RefundRequest request) {
        return shop.createRefund(request);
    }
}
