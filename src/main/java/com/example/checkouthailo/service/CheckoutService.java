package com.example.checkouthailo.service;

import com.example.checkouthailo.dto.CartItem;
import com.example.checkouthailo.dto.CartSummary;
import com.example.checkouthailo.dto.CheckoutResult;
import com.example.checkouthailo.entity.Order;
import com.example.checkouthailo.entity.OrderItem;
import com.example.checkouthailo.exception.EmptyCartException;
import com.example.checkouthailo.exception.ItemNotFoundException;
import com.example.checkouthailo.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckoutService {
    
    private final CartService cartService;
    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;
    
    @Transactional
    public CheckoutResult checkout(String cartId) {
        List<CartItem> cartItems = cartService.getCartItems(cartId);

        if (cartItems.isEmpty()) {
            throw new EmptyCartException(cartId);
        }

        // Get cart summary with pre-calculated pricing
        CartSummary cartSummary = cartService.getCartSummary(cartId);

        // Create and save order
        Order order = new Order();
        order.setTotalAmount(cartSummary.finalTotal());
        
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setItem(inventoryService.getItemById(cartItem.getItemId())
                    .orElseThrow(() -> new ItemNotFoundException(cartItem.getItemId())));
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            orderItem.setTotalPrice(cartItem.getUnitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            order.addOrderItem(orderItem);
        }
        
        Order savedOrder = orderRepository.save(order);
        
        // Clear cart after successful checkout
        cartService.clearCart(cartId);
        
        log.info("Checkout completed for cart {} with order id {}", cartId, savedOrder.getId());

        // Collect applied offers from cart items
        List<String> appliedOffers = cartItems.stream()
              .filter(cartItem -> cartItem.getAppliedOffer() != null)
              .map(cartItem -> cartItem.getItemName() + ": " + cartItem.getAppliedOffer() +
                    " (saved " + cartItem.getDiscountAmount() + ")")
              .toList();

        return new CheckoutResult(
                savedOrder.getId(),
                cartItems,
                cartSummary.subtotal(),
                cartSummary.totalDiscount(),
                cartSummary.finalTotal(),
                appliedOffers
        );
    }
}
