package com.example.checkouthailo.config.service;

import com.example.checkouthailo.dto.CartItem;
import com.example.checkouthailo.entity.Product;
import com.example.checkouthailo.exception.InvalidQuantityException;
import com.example.checkouthailo.exception.ItemNotFoundException;
import com.example.checkouthailo.service.CartService;
import com.example.checkouthailo.service.InventoryService;
import com.example.checkouthailo.service.PricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private InventoryService inventoryService;

    @Mock
    private PricingService pricingService;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @InjectMocks
    private CartService cartService;

    private Product apple;
    private CartItem appleCartItem;

    @BeforeEach
    void setUp() {
        apple = new Product();
        apple.setId(1L);
        apple.setName("Apple");
        apple.setUnitPrice(new BigDecimal("0.50"));
        apple.setOfferQuantity(3);
        apple.setOfferPrice(new BigDecimal("1.30"));

        appleCartItem = new CartItem();
        appleCartItem.setItemId(1L);
        appleCartItem.setItemName("Apple");
        appleCartItem.setQuantity(2);
        appleCartItem.setUnitPrice(new BigDecimal("0.50"));
        appleCartItem.setTotalPrice(new BigDecimal("1.00"));
        appleCartItem.setRegularPrice(new BigDecimal("1.00"));
        appleCartItem.setDiscountAmount(BigDecimal.ZERO);
    }

    @Test
    void addItemToCart_NewCart_GeneratesCartId() {
        // Given
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(inventoryService.getItemById(1L)).thenReturn(Optional.of(apple));
        when(hashOperations.get(anyString(), eq("item:1"))).thenReturn(null);
        when(pricingService.calculateItemPricing(any(CartItem.class))).thenReturn(appleCartItem);

        // When
        String cartId = cartService.addItemToCart(null, 1L, 2);

        // Then
        assertNotNull(cartId);
        assertFalse(cartId.trim().isEmpty());
        verify(hashOperations).put(argThat(key -> key.startsWith("cart:")), eq("item:1"), any(CartItem.class));
        verify(redisTemplate).expire(argThat(key -> key.startsWith("cart:")), eq(24L), eq(TimeUnit.HOURS));
    }

    @Test
    void addItemToCart_ExistingCart_UsesProvidedCartId() {
        // Given
        String existingCartId = "existing-cart-123";
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(inventoryService.getItemById(1L)).thenReturn(Optional.of(apple));
        when(hashOperations.get("cart:" + existingCartId, "item:1")).thenReturn(null);
        when(pricingService.calculateItemPricing(any(CartItem.class))).thenReturn(appleCartItem);

        // When
        String cartId = cartService.addItemToCart(existingCartId, 1L, 2);

        // Then
        assertEquals(existingCartId, cartId);
        verify(hashOperations).put(eq("cart:" + existingCartId), eq("item:1"), any(CartItem.class));
        verify(redisTemplate).expire(eq("cart:" + existingCartId), eq(24L), eq(TimeUnit.HOURS));
    }

    @Test
    void addItemToCart_ExistingItem_IncrementsQuantity() {
        // Given
        String cartId = "cart-123";
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);

        CartItem existingItem = new CartItem();
        existingItem.setItemId(1L);
        existingItem.setQuantity(1);

        when(inventoryService.getItemById(1L)).thenReturn(Optional.of(apple));
        when(hashOperations.get("cart:" + cartId, "item:1")).thenReturn(existingItem);

        CartItem updatedItem = new CartItem();
        updatedItem.setQuantity(3); // 1 + 2
        when(pricingService.calculateItemPricing(any(CartItem.class))).thenReturn(updatedItem);

        // When
        String result = cartService.addItemToCart(cartId, 1L, 2);

        // Then
        assertEquals(cartId, result);
        verify(pricingService).calculateItemPricing(argThat(item -> item.getQuantity() == 3));
    }

    @Test
    void addItemToCart_InvalidQuantity_ThrowsException() {
        // When & Then
        assertThrows(InvalidQuantityException.class,
                () -> cartService.addItemToCart("cart-123", 1L, 0));
        assertThrows(InvalidQuantityException.class, 
                () -> cartService.addItemToCart("cart-123", 1L, -1));
    }

    @Test
    void addItemToCart_ItemNotFound_ThrowsException() {
        // Given
        when(inventoryService.getItemById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ItemNotFoundException.class,
                () -> cartService.addItemToCart("cart-123", 999L, 1));
    }

    @Test
    void removeItemFromCart_PartialRemoval_UpdatesQuantity() {
        // Given
        String cartId = "cart-123";
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);

        CartItem existingItem = new CartItem();
        existingItem.setItemId(1L);
        existingItem.setQuantity(3);

        when(hashOperations.get("cart:" + cartId, "item:1")).thenReturn(existingItem);

        CartItem updatedItem = new CartItem();
        updatedItem.setQuantity(2); // 3 - 1
        when(pricingService.calculateItemPricing(any(CartItem.class))).thenReturn(updatedItem);

        // When
        cartService.removeItemFromCart(cartId, 1L, 1);

        // Then
        verify(pricingService).calculateItemPricing(argThat(item -> item.getQuantity() == 2));
        verify(hashOperations).put(eq("cart:" + cartId), eq("item:1"), any(CartItem.class));
    }

    @Test
    void removeItemFromCart_CompleteRemoval_DeletesItem() {
        // Given
        String cartId = "cart-123";
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);

        CartItem existingItem = new CartItem();
        existingItem.setItemId(1L);
        existingItem.setItemName("Apple");
        existingItem.setQuantity(2);

        when(hashOperations.get("cart:" + cartId, "item:1")).thenReturn(existingItem);

        // When
        cartService.removeItemFromCart(cartId, 1L, 2);

        // Then
        verify(hashOperations).delete("cart:" + cartId, "item:1");
        verify(pricingService, never()).calculateItemPricing(any());
    }

    @Test
    void removeItemFromCart_InvalidQuantity_ThrowsException() {
        // When & Then
        assertThrows(InvalidQuantityException.class, 
                () -> cartService.removeItemFromCart("cart-123", 1L, 0));
        assertThrows(InvalidQuantityException.class, 
                () -> cartService.removeItemFromCart("cart-123", 1L, -1));
    }

    @Test
    void getCartItems_ReturnsItemsList() {
        // Given
        String cartId = "cart-123";
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);

        Map<Object, Object> cartData = new HashMap<>();
        cartData.put("item:1", appleCartItem);

        when(hashOperations.entries("cart:" + cartId)).thenReturn(cartData);

        // When
        List<CartItem> result = cartService.getCartItems(cartId);

        // Then
        assertEquals(1, result.size());
        assertEquals(appleCartItem, result.get(0));
    }

    @Test
    void clearCart_DeletesCartFromRedis() {
        // Given
        String cartId = "cart-123";

        // When
        cartService.clearCart(cartId);

        // Then
        verify(redisTemplate).delete("cart:" + cartId);
    }

    @Test
    void isCartEmpty_EmptyCart_ReturnsTrue() {
        // Given
        String cartId = "cart-123";
        when(redisTemplate.hasKey("cart:" + cartId)).thenReturn(false);

        // When
        boolean result = cartService.isCartEmpty(cartId);

        // Then
        assertTrue(result);
    }

    @Test
    void isCartEmpty_CartWithItems_ReturnsFalse() {
        // Given
        String cartId = "cart-123";
        when(redisTemplate.hasKey("cart:" + cartId)).thenReturn(true);
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.size("cart:" + cartId)).thenReturn(2L);

        // When
        boolean result = cartService.isCartEmpty(cartId);

        // Then
        assertFalse(result);
    }
}
