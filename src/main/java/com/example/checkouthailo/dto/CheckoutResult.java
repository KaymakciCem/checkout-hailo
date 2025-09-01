package com.example.checkouthailo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Checkout result with order details and pricing breakdown")
public record CheckoutResult(
        @Schema(description = "Generated order ID", example = "12345")
        Long orderId,

        @Schema(description = "List of items that were checked out")
        List<CartItem> items,

        @Schema(description = "Subtotal before discounts", example = "3.00")
        BigDecimal subtotal,

        @Schema(description = "Total discount applied", example = "0.40")
        BigDecimal totalDiscount,

        @Schema(description = "Final total amount", example = "2.60")
        BigDecimal totalAmount,

        @Schema(description = "List of applied offers", example = "[\"Apple: 3 for 1.30 (saved 0.20)\"]")
        List<String> appliedOffers
) {}
