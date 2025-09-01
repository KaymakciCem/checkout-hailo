package com.example.checkouthailo.service;

import com.example.checkouthailo.dto.CartItem;
import com.example.checkouthailo.dto.CartSummary;
import com.example.checkouthailo.entity.Product;
import com.example.checkouthailo.exception.InvalidQuantityException;
import com.example.checkouthailo.exception.ItemNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final InventoryService inventoryService;
    private final PricingService pricingService;
    
    private static final String CART_KEY_PREFIX = "cart:";
    private static final long CART_EXPIRATION_HOURS = 24;
    
    public String addItemToCart(String cartId, final Long itemId, final Integer quantity) {
        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity);
        }

        Product item = inventoryService.getItemById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        // Generate cart ID if not provided
        if (cartId == null || cartId.trim().isEmpty()) {
            cartId = UUID.randomUUID().toString();
            log.info("Generated new cart ID: {}", cartId);
        }

        String cartKey = CART_KEY_PREFIX + cartId;
        String itemKey = "item:" + itemId;

        // Get existing cart item or create new one
        CartItem cartItem = (CartItem) redisTemplate.opsForHash().get(cartKey, itemKey);

        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setItemId(itemId);
            cartItem.setItemName(item.getName());
            cartItem.setQuantity(quantity);
        } else {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        }

        // Calculate pricing with offers for this item
        cartItem = pricingService.calculateItemPricing(cartItem);

        redisTemplate.opsForHash().put(cartKey, itemKey, cartItem);
        redisTemplate.expire(cartKey, CART_EXPIRATION_HOURS, TimeUnit.HOURS);

        log.info("Added {} {} to cart {} (total price: {} cents)",
                quantity, item.getName(), cartId, cartItem.getTotalPrice());
        return cartId;
    }
    
    public void removeItemFromCart(final String cartId, final Long itemId, final Integer quantity) {
        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity);
        }

        String cartKey = CART_KEY_PREFIX + cartId;
        String itemKey = "item:" + itemId;
        
        CartItem cartItem = (CartItem) redisTemplate.opsForHash().get(cartKey, itemKey);
        
        if (cartItem != null) {
            int newQuantity = cartItem.getQuantity() - quantity;
            if (newQuantity <= 0) {
                redisTemplate.opsForHash().delete(cartKey, itemKey);
                log.info("Removed all {} from cart {}", cartItem.getItemName(), cartId);
            } else {
                cartItem.setQuantity(newQuantity);
                // Recalculate pricing with new quantity
                cartItem = pricingService.calculateItemPricing(cartItem);
                redisTemplate.opsForHash().put(cartKey, itemKey, cartItem);
                log.info("Reduced {} quantity to {} in cart {} (new total price: {} cents)",
                        cartItem.getItemName(), newQuantity, cartId, cartItem.getTotalPrice());
            }
        }
    }
    
    public List<CartItem> getCartItems(String cartId) {
        String cartKey = CART_KEY_PREFIX + cartId;
        Map<Object, Object> cartData = redisTemplate.opsForHash().entries(cartKey);

        List<CartItem> cartItems = new ArrayList<>();
        for (Object value : cartData.values()) {
            cartItems.add((CartItem) value);
        }

        return cartItems;
    }

    public CartSummary getCartSummary(String cartId) {
        List<CartItem> cartItems = getCartItems(cartId);

        if (cartItems.isEmpty()) {
            return new CartSummary(cartId, cartItems, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0);
        }

        PricingService.CartTotals totals = pricingService.calculateCartTotals(cartItems);
        int itemCount = cartItems.stream().mapToInt(CartItem::getQuantity).sum();

        return new CartSummary(cartId, cartItems, totals.subtotal,
                             totals.totalDiscount, totals.finalTotal, itemCount);
    }
    
    public void clearCart(String cartId) {
        String cartKey = CART_KEY_PREFIX + cartId;
        redisTemplate.delete(cartKey);
        log.info("Cleared cart {}", cartId);
    }
    
    public boolean isCartEmpty(String cartId) {
        String cartKey = CART_KEY_PREFIX + cartId;
        return !redisTemplate.hasKey(cartKey) || redisTemplate.opsForHash().size(cartKey) == 0;
    }
}
