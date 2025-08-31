package com.example.checkouthailo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Request to update item offer")
public record UpdateOfferRequest(
        @Schema(description = "Quantity required for offer (null to remove offer)", example = "4")
        Integer offerQuantity,
        
        @Schema(description = "Offer price (null to remove offer)", example = "1.80")
        BigDecimal offerPrice
) {}
