package com.example.checkouthailo.api;

import com.example.checkouthailo.dto.AddItemRequest;
import com.example.checkouthailo.dto.AddItemResponse;
import com.example.checkouthailo.dto.CartSummary;
import com.example.checkouthailo.dto.CheckoutResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Cart Management", description = "APIs for managing shopping cart operations")
public interface CartApi {

    @Operation(
            summary = "Add item to cart",
            description = "Add an item to the shopping cart. If no cartId is provided, a new cart will be created and returned."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item added successfully",
                    content = @Content(schema = @Schema(implementation = AddItemResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Item not found")
    })
    ResponseEntity<AddItemResponse> addItemToCart(
            @Parameter(description = "Request containing item ID and quantity")
            @Valid @RequestBody AddItemRequest request,
            
            @Parameter(description = "Optional cart ID. If not provided, a new cart will be created")
            @RequestParam(required = false) String cartId
    );

    @Operation(
            summary = "Remove item from cart",
            description = "Remove specified quantity of an item from the cart"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item removed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid quantity"),
            @ApiResponse(responseCode = "404", description = "Cart or item not found")
    })
    ResponseEntity<String> removeItemFromCart(
            @Parameter(description = "Cart ID", required = true)
            @PathVariable String cartId,
            
            @Parameter(description = "Item ID to remove", required = true)
            @PathVariable Long itemId,
            
            @Parameter(description = "Quantity to remove (default: 1)")
            @RequestParam(defaultValue = "1") Integer quantity
    );

    @Operation(
            summary = "Get cart summary",
            description = "Retrieve cart contents with real-time pricing, discounts, and totals"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart retrieved successfully",
                    content = @Content(schema = @Schema(implementation = CartSummary.class))),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    ResponseEntity<CartSummary> getCart(
            @Parameter(description = "Cart ID", required = true)
            @PathVariable String cartId
    );

    @Operation(
            summary = "Clear cart",
            description = "Remove all items from the cart"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart cleared successfully"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    ResponseEntity<String> clearCart(
            @Parameter(description = "Cart ID", required = true)
            @PathVariable String cartId
    );

    @Operation(
            summary = "Checkout cart",
            description = "Process checkout, create order, and clear cart. Applies all available discounts and offers."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Checkout completed successfully",
                    content = @Content(schema = @Schema(implementation = CheckoutResult.class))),
            @ApiResponse(responseCode = "400", description = "Cart is empty"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    ResponseEntity<CheckoutResult> checkout(
            @Parameter(description = "Cart ID", required = true)
            @PathVariable String cartId
    );
}
