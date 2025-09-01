package com.example.checkouthailo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Schema(description = "Cart item with pricing and discount information")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem implements Serializable {

    @Schema(description = "Item ID", example = "1")
    private Long itemId;

    @Schema(description = "Item name", example = "Apple")
    private String itemName;

    @Schema(description = "Quantity in cart", example = "3")
    private Integer quantity;

    @Schema(description = "Price per unit", example = "0.50")
    private BigDecimal unitPrice;

    @Schema(description = "Total price with offers applied", example = "1.30")
    private BigDecimal totalPrice;

    @Schema(description = "Regular price without offers", example = "1.50")
    private BigDecimal regularPrice;

    @Schema(description = "Discount amount saved", example = "0.20")
    private BigDecimal discountAmount;

    @Schema(description = "Applied offer description", example = "3 for 1.30")
    private String appliedOffer;
}
