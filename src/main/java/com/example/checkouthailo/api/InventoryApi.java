package com.example.checkouthailo.api;

import com.example.checkouthailo.dto.CreateItemRequest;
import com.example.checkouthailo.dto.ProductDto;
import com.example.checkouthailo.dto.UpdateItemRequest;
import com.example.checkouthailo.dto.UpdateOfferRequest;
import com.example.checkouthailo.dto.UpdatePriceRequest;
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

import java.util.List;

@Tag(name = "Inventory Management", description = "APIs for managing store inventory and item pricing")
public interface InventoryApi {

    @Operation(
            summary = "Get all items",
            description = "Retrieve all items in the inventory with current pricing and offers"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Items retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductDto.class)))
    })
    ResponseEntity<List<ProductDto>> getAllItems();

    @Operation(
            summary = "Get item by ID",
            description = "Retrieve a specific item by its unique identifier"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item found",
                    content = @Content(schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "404", description = "Item not found")
    })
    ResponseEntity<ProductDto> getItemById(@PathVariable Long id);

    @Operation(
            summary = "Get item by name",
            description = "Retrieve a specific item by its name"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item found",
                    content = @Content(schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "404", description = "Item not found")
    })
    ResponseEntity<ProductDto> getItemByName(@PathVariable String name);

    @Operation(
            summary = "Add new item",
            description = "Add a new item to the inventory with pricing and optional offers"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item added successfully",
                    content = @Content(schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid item data")
    })
    ResponseEntity<ProductDto> addItem(@Valid @RequestBody CreateItemRequest item);

    @Operation(
            summary = "Update entire item",
            description = "Update all fields of an existing item"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item updated successfully",
                    content = @Content(schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "404", description = "Item not found"),
            @ApiResponse(responseCode = "400", description = "Invalid item data")
    })
    ResponseEntity<ProductDto> updateItem(
            @Parameter(description = "Item ID", required = true)
            @PathVariable Long id,

            @Parameter(description = "Updated item details")
            @Valid @RequestBody UpdateItemRequest updatedItem
    );

    @Operation(
            summary = "Update item price",
            description = "Update only the unit price of an item"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Price updated successfully",
                    content = @Content(schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "404", description = "Item not found"),
            @ApiResponse(responseCode = "400", description = "Invalid price format")
    })
    ResponseEntity<ProductDto> updateItemPrice(
            @Parameter(description = "Item ID", required = true)
            @PathVariable Long id,

            @Parameter(description = "Price update request")
            @Valid @RequestBody UpdatePriceRequest request
    );

    @Operation(
            summary = "Update item offer",
            description = "Update the special offer for an item (quantity and price for bulk discount)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Offer updated successfully",
                    content = @Content(schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "404", description = "Item not found"),
            @ApiResponse(responseCode = "400", description = "Invalid offer data")
    })
    ResponseEntity<ProductDto> updateItemOffer(
            @Parameter(description = "Item ID", required = true)
            @PathVariable Long id,

            @Parameter(description = "Offer update request")
            @Valid @RequestBody UpdateOfferRequest request
    );

    @Operation(
            summary = "Reload inventory cache",
            description = "Manually reload the inventory cache from database"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cache reloaded successfully")
    })
    ResponseEntity<String> reloadCache();
}
