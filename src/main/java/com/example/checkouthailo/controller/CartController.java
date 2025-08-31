package com.example.checkouthailo.controller;

import com.example.checkouthailo.api.CartApi;
import com.example.checkouthailo.dto.AddItemRequest;
import com.example.checkouthailo.dto.AddItemResponse;
import com.example.checkouthailo.dto.CartSummary;
import com.example.checkouthailo.dto.CheckoutResult;
import com.example.checkouthailo.exception.EmptyCartException;
import com.example.checkouthailo.service.CartService;
import com.example.checkouthailo.service.CheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Slf4j
public class CartController implements CartApi {

    private final CartService cartService;
    private final CheckoutService checkoutService;
    
    @PostMapping("/items")
    public ResponseEntity<AddItemResponse> addItemToCart(
            @Valid @RequestBody AddItemRequest request,
            @RequestParam(required = false) String cartId) {

        final String finalCartId = cartService.addItemToCart(cartId, request.itemId(), request.quantity());
        return ResponseEntity.ok(new AddItemResponse(finalCartId, "Item added to cart successfully"));
    }
    
    @DeleteMapping("/{cartId}/items/{itemId}")
    public ResponseEntity<String> removeItemFromCart(
            @PathVariable String cartId,
            @PathVariable Long itemId,
            @RequestParam(defaultValue = "1") Integer quantity) {

        cartService.removeItemFromCart(cartId, itemId, quantity);
        return ResponseEntity.ok("Item removed from cart successfully");
    }
    
    @GetMapping("/{cartId}")
    public ResponseEntity<CartSummary> getCart(@PathVariable String cartId) {
        CartSummary cartSummary = cartService.getCartSummary(cartId);
        return ResponseEntity.ok(cartSummary);
    }
    
    @DeleteMapping("/{cartId}")
    public ResponseEntity<String> clearCart(@PathVariable String cartId) {
        cartService.clearCart(cartId);
        return ResponseEntity.ok("Cart cleared successfully");
    }
    
    @PostMapping("/{cartId}/checkout")
    public ResponseEntity<CheckoutResult> checkout(@PathVariable String cartId) {
        if (cartService.isCartEmpty(cartId)) {
            throw new EmptyCartException(cartId);
        }

        CheckoutResult result = checkoutService.checkout(cartId);
        return ResponseEntity.ok(result);
    }
}
