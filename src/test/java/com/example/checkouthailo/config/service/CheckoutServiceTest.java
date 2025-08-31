package com.example.checkouthailo.config.service;

import com.example.checkouthailo.dto.CartItem;
import com.example.checkouthailo.dto.CartSummary;
import com.example.checkouthailo.dto.CheckoutResult;
import com.example.checkouthailo.entity.Product;
import com.example.checkouthailo.entity.Order;
import com.example.checkouthailo.exception.EmptyCartException;
import com.example.checkouthailo.exception.ItemNotFoundException;
import com.example.checkouthailo.repository.OrderRepository;
import com.example.checkouthailo.service.CartService;
import com.example.checkouthailo.service.CheckoutService;
import com.example.checkouthailo.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock
    private CartService cartService;

    @Mock
    private InventoryService inventoryService;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private CheckoutService checkoutService;

    private String cartId;
    private Product apple;
    private CartItem appleCartItem;
    private CartSummary cartSummary;

    @BeforeEach
    void setUp() {
        cartId = "cart-123";

        apple = new Product();
        apple.setId(1L);
        apple.setName("Apple");
        apple.setUnitPrice(new BigDecimal("0.50"));
        apple.setOfferQuantity(3);
        apple.setOfferPrice(new BigDecimal("1.30"));

        appleCartItem = new CartItem();
        appleCartItem.setItemId(1L);
        appleCartItem.setItemName("Apple");
        appleCartItem.setQuantity(3);
        appleCartItem.setUnitPrice(new BigDecimal("0.50"));
        appleCartItem.setTotalPrice(new BigDecimal("1.30"));
        appleCartItem.setRegularPrice(new BigDecimal("1.50"));
        appleCartItem.setDiscountAmount(new BigDecimal("0.20"));
        appleCartItem.setAppliedOffer("3 for 1.30");

        cartSummary = new CartSummary(
                cartId,
                Arrays.asList(appleCartItem),
                new BigDecimal("1.50"), // subtotal
                new BigDecimal("0.20"), // discount
                new BigDecimal("1.30"), // final total
                3 // item count
        );
    }

    @Test
    void checkout_ValidCart_CreatesOrderAndClearsCart() {
        // Given
        when(cartService.getCartItems(cartId)).thenReturn(Arrays.asList(appleCartItem));
        when(cartService.getCartSummary(cartId)).thenReturn(cartSummary);
        when(inventoryService.getItemById(1L)).thenReturn(Optional.of(apple));

        Order savedOrder = new Order();
        savedOrder.setId(100L);
        savedOrder.setTotalAmount(new BigDecimal("1.30"));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        // When
        CheckoutResult result = checkoutService.checkout(cartId);

        // Then
        assertNotNull(result);
        assertEquals(100L, result.orderId());
        assertEquals(1, result.items().size());
        assertEquals(new BigDecimal("1.50"), result.subtotal());
        assertEquals(new BigDecimal("0.20"), result.totalDiscount());
        assertEquals(new BigDecimal("1.30"), result.totalAmount());
        assertEquals(1, result.appliedOffers().size());
        assertTrue(result.appliedOffers().get(0).contains("Apple: 3 for 1.30"));

        verify(orderRepository).save(any(Order.class));
        verify(cartService).clearCart(cartId);
    }

    @Test
    void checkout_EmptyCart_ThrowsException() {
        // Given
        when(cartService.getCartItems(cartId)).thenReturn(Collections.emptyList());

        // When & Then
        assertThrows(EmptyCartException.class, () -> checkoutService.checkout(cartId));
        verify(orderRepository, never()).save(any());
        verify(cartService, never()).clearCart(any());
    }

    @Test
    void checkout_ItemNotFound_ThrowsException() {
        // Given
        when(cartService.getCartItems(cartId)).thenReturn(Arrays.asList(appleCartItem));
        when(cartService.getCartSummary(cartId)).thenReturn(cartSummary);
        when(inventoryService.getItemById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ItemNotFoundException.class, () -> checkoutService.checkout(cartId));
        verify(orderRepository, never()).save(any());
        verify(cartService, never()).clearCart(any());
    }

    @Test
    void checkout_MultipleItemsWithMixedOffers_CalculatesCorrectly() {
        // Given
        CartItem peachCartItem = new CartItem();
        peachCartItem.setItemId(2L);
        peachCartItem.setItemName("Peach");
        peachCartItem.setQuantity(2);
        peachCartItem.setUnitPrice(new BigDecimal("0.60"));
        peachCartItem.setTotalPrice(new BigDecimal("1.20"));
        peachCartItem.setRegularPrice(new BigDecimal("1.20"));
        peachCartItem.setDiscountAmount(BigDecimal.ZERO);
        peachCartItem.setAppliedOffer(null);

        List<CartItem> mixedItems = Arrays.asList(appleCartItem, peachCartItem);
        CartSummary mixedCartSummary = new CartSummary(
                cartId,
                mixedItems,
                new BigDecimal("2.70"), // 1.50 + 1.20
                new BigDecimal("0.20"), // only apple discount
                new BigDecimal("2.50"), // 1.30 + 1.20
                5 // 3 + 2 items
        );

        Product peach = new Product();
        peach.setId(2L);
        peach.setName("Peach");
        peach.setUnitPrice(new BigDecimal("0.60"));

        when(cartService.getCartItems(cartId)).thenReturn(mixedItems);
        when(cartService.getCartSummary(cartId)).thenReturn(mixedCartSummary);
        when(inventoryService.getItemById(1L)).thenReturn(Optional.of(apple));
        when(inventoryService.getItemById(2L)).thenReturn(Optional.of(peach));

        Order savedOrder = new Order();
        savedOrder.setId(200L);
        savedOrder.setTotalAmount(new BigDecimal("2.50"));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        // When
        CheckoutResult result = checkoutService.checkout(cartId);

        // Then
        assertEquals(200L, result.orderId());
        assertEquals(2, result.items().size());
        assertEquals(new BigDecimal("2.70"), result.subtotal());
        assertEquals(new BigDecimal("0.20"), result.totalDiscount());
        assertEquals(new BigDecimal("2.50"), result.totalAmount());
        assertEquals(1, result.appliedOffers().size()); // Only apple has offer
    }
}
