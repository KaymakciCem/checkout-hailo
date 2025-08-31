package com.example.checkouthailo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Complete cart summary with items and pricing totals")
public record CartSummary(
        @Schema(description = "Cart ID", example = "550e8400-e29b-41d4-a716-446655440000")
        String cartId,

        @Schema(description = "List of items in the cart")
        List<CartItem> items,

        @Schema(description = "Subtotal before discounts", example = "1.50")
        BigDecimal subtotal,

        @Schema(description = "Total discount applied", example = "0.20")
        BigDecimal totalDiscount,

        @Schema(description = "Final total after discounts", example = "1.30")
        BigDecimal finalTotal,

        @Schema(description = "Total number of items", example = "3")
        Integer itemCount
) {}
