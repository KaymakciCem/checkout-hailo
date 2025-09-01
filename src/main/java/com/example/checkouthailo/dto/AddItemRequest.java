package com.example.checkouthailo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request to add an item to the cart")
public record AddItemRequest(
        @Schema(description = "ID of the item to add", example = "1")
        @NotNull(message = "Item ID cannot be null")
        Long itemId,

        @Schema(description = "Quantity of items to add", example = "2")
        @NotNull(message = "Quantity cannot be null")
        @Positive(message = "Quantity must be positive")
        Integer quantity
) {}
