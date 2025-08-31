package com.example.checkouthailo.config.service;

import com.example.checkouthailo.dto.CartItem;
import com.example.checkouthailo.entity.Product;
import com.example.checkouthailo.service.InventoryService;
import com.example.checkouthailo.service.PricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private PricingService pricingService;

    private Product appleWithOffer;
    private Product peachWithoutOffer;

    @BeforeEach
    void setUp() {
        // Apple: 0.50 each or 3 for 1.30
        appleWithOffer = new Product();
        appleWithOffer.setId(1L);
        appleWithOffer.setName("Apple");
        appleWithOffer.setUnitPrice(new BigDecimal("0.50"));
        appleWithOffer.setOfferQuantity(3);
        appleWithOffer.setOfferPrice(new BigDecimal("1.30"));

        // Peach: 0.60 each, no offer
        peachWithoutOffer = new Product();
        peachWithoutOffer.setId(2L);
        peachWithoutOffer.setName("Peach");
        peachWithoutOffer.setUnitPrice(new BigDecimal("0.60"));
        peachWithoutOffer.setOfferQuantity(null);
        peachWithoutOffer.setOfferPrice(null);
    }

    @Test
    void calculateItemPricing_SingleApple_NoOfferApplied() {
        // Given
        CartItem cartItem = new CartItem();
        cartItem.setItemId(1L);
        cartItem.setQuantity(1);
        
        when(inventoryService.getItemById(1L)).thenReturn(Optional.of(appleWithOffer));

        // When
        CartItem result = pricingService.calculateItemPricing(cartItem);

        // Then
        assertEquals(new BigDecimal("0.50"), result.getUnitPrice());
        assertEquals(new BigDecimal("0.50"), result.getRegularPrice());
        assertEquals(new BigDecimal("0.50"), result.getTotalPrice());
        assertEquals(BigDecimal.ZERO, result.getDiscountAmount());
        assertNull(result.getAppliedOffer());
    }

    @Test
    void calculateItemPricing_ThreeApples_OfferApplied() {
        // Given
        CartItem cartItem = new CartItem();
        cartItem.setItemId(1L);
        cartItem.setQuantity(3);
        
        when(inventoryService.getItemById(1L)).thenReturn(Optional.of(appleWithOffer));

        // When
        CartItem result = pricingService.calculateItemPricing(cartItem);

        // Then
        assertEquals(new BigDecimal("0.50"), result.getUnitPrice());
        assertEquals(new BigDecimal("1.50"), result.getRegularPrice()); // 3 * 0.50
        assertEquals(new BigDecimal("1.30"), result.getTotalPrice()); // Offer price
        assertEquals(new BigDecimal("0.20"), result.getDiscountAmount()); // 1.50 - 1.30
        assertEquals("3 for 1.30", result.getAppliedOffer());
    }

    @Test
    void calculateItemPricing_FiveApples_PartialOfferApplied() {
        // Given
        CartItem cartItem = new CartItem();
        cartItem.setItemId(1L);
        cartItem.setQuantity(5);
        
        when(inventoryService.getItemById(1L)).thenReturn(Optional.of(appleWithOffer));

        // When
        CartItem result = pricingService.calculateItemPricing(cartItem);

        // Then
        assertEquals(new BigDecimal("0.50"), result.getUnitPrice());
        assertEquals(new BigDecimal("2.50"), result.getRegularPrice()); // 5 * 0.50
        assertEquals(new BigDecimal("2.30"), result.getTotalPrice()); // 1.30 + (2 * 0.50)
        assertEquals(new BigDecimal("0.20"), result.getDiscountAmount()); // 2.50 - 2.30
        assertEquals("3 for 1.30", result.getAppliedOffer());
    }

    @Test
    void calculateCartTotals_MultipleItems_CorrectTotals() {
        // Given
        CartItem appleItem = new CartItem();
        appleItem.setRegularPrice(new BigDecimal("1.50"));
        appleItem.setTotalPrice(new BigDecimal("1.30"));
        appleItem.setDiscountAmount(new BigDecimal("0.20"));

        CartItem peachItem = new CartItem();
        peachItem.setRegularPrice(new BigDecimal("1.20"));
        peachItem.setTotalPrice(new BigDecimal("1.20"));
        peachItem.setDiscountAmount(BigDecimal.ZERO);

        List<CartItem> cartItems = Arrays.asList(appleItem, peachItem);

        // When
        PricingService.CartTotals result = pricingService.calculateCartTotals(cartItems);

        // Then
        assertEquals(new BigDecimal("2.70"), result.subtotal); // 1.50 + 1.20
        assertEquals(new BigDecimal("0.20"), result.totalDiscount); // 0.20 + 0.00
        assertEquals(new BigDecimal("2.50"), result.finalTotal); // 1.30 + 1.20
    }

    @Test
    void calculateItemPricing_ItemNotFound_ThrowsException() {
        // Given
        CartItem cartItem = new CartItem();
        cartItem.setItemId(999L);
        cartItem.setQuantity(1);
        
        when(inventoryService.getItemById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> pricingService.calculateItemPricing(cartItem));
    }
}
