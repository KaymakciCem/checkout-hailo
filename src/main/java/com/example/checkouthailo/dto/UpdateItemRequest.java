package com.example.checkouthailo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Request to update an existing item")
public record UpdateItemRequest(
        @Schema(description = "Item name", example = "Apple")
        @NotBlank(message = "Item name cannot be blank")
        String name,
        
        @Schema(description = "Price per unit", example = "0.55")
        @NotNull(message = "Unit price cannot be null")
        @Positive(message = "Unit price must be positive")
        BigDecimal unitPrice,
        
        @Schema(description = "Quantity required for special offer", example = "3")
        Integer offerQuantity,
        
        @Schema(description = "Special offer price for bulk quantity", example = "1.50")
        BigDecimal offerPrice
) {}
