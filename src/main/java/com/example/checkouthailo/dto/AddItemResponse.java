package com.example.checkouthailo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response after adding an item to cart")
public record AddItemResponse(
        @Schema(description = "Cart ID (generated if new cart)", example = "550e8400-e29b-41d4-a716-446655440000")
        String cartId,

        @Schema(description = "Success message", example = "Item added to cart successfully")
        String message
) {}
