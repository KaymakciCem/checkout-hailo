package com.example.checkouthailo.service;

import com.example.checkouthailo.dto.CartItem;
import com.example.checkouthailo.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PricingService {
    
    private final InventoryService inventoryService;
    
    /**
     * Calculate pricing for a single cart item with offers applied
     */
    public CartItem calculateItemPricing(CartItem cartItem) {
        Product item = inventoryService.getItemById(cartItem.getItemId())
                .orElseThrow(() -> new RuntimeException("Item not found"));

        int quantity = cartItem.getQuantity();
        BigDecimal regularPrice = item.getUnitPrice().multiply(BigDecimal.valueOf(quantity));

        cartItem.setRegularPrice(regularPrice);
        cartItem.setUnitPrice(item.getUnitPrice());

        // Apply special offers if available
        if (item.hasOffer() && quantity >= item.getOfferQuantity()) {
            int offerGroups = quantity / item.getOfferQuantity();
            int remainingItems = quantity % item.getOfferQuantity();

            BigDecimal discountedPrice = item.getOfferPrice().multiply(BigDecimal.valueOf(offerGroups))
                    .add(item.getUnitPrice().multiply(BigDecimal.valueOf(remainingItems)));
            BigDecimal discount = regularPrice.subtract(discountedPrice);

            cartItem.setTotalPrice(discountedPrice);
            cartItem.setDiscountAmount(discount);
            cartItem.setAppliedOffer(String.format("%d for %s",
                    item.getOfferQuantity(), item.getOfferPrice()));

            log.debug("Applied offer for {}: {} items, saved {} ",
                    item.getName(), quantity, discount);
        } else {
            // No offer applied
            cartItem.setTotalPrice(regularPrice);
            cartItem.setDiscountAmount(BigDecimal.ZERO);
            cartItem.setAppliedOffer(null);
        }

        return cartItem;
    }
    
    /**
     * Calculate total pricing for all cart items
     */
    public CartTotals calculateCartTotals(List<CartItem> cartItems) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal finalTotal = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            subtotal = subtotal.add(cartItem.getRegularPrice());
            totalDiscount = totalDiscount.add(cartItem.getDiscountAmount());
            finalTotal = finalTotal.add(cartItem.getTotalPrice());
        }

        return new CartTotals(subtotal, totalDiscount, finalTotal);
    }

    public static class CartTotals {
        public final BigDecimal subtotal;
        public final BigDecimal totalDiscount;
        public final BigDecimal finalTotal;

        public CartTotals(BigDecimal subtotal, BigDecimal totalDiscount, BigDecimal finalTotal) {
            this.subtotal = subtotal;
            this.totalDiscount = totalDiscount;
            this.finalTotal = finalTotal;
        }
    }
}
