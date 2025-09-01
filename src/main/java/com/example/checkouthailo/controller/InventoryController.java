package com.example.checkouthailo.controller;

import com.example.checkouthailo.api.InventoryApi;
import com.example.checkouthailo.dto.CreateItemRequest;
import com.example.checkouthailo.dto.ProductDto;
import com.example.checkouthailo.dto.UpdateItemRequest;
import com.example.checkouthailo.dto.UpdateOfferRequest;
import com.example.checkouthailo.dto.UpdatePriceRequest;
import com.example.checkouthailo.entity.Product;
import com.example.checkouthailo.mapper.ItemMapper;
import com.example.checkouthailo.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController implements InventoryApi {

    private final InventoryService inventoryService;
    private final ItemMapper itemMapper;
    
    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllItems() {
        List<Product> items = inventoryService.getAllItems();
        List<ProductDto> productDtos = itemMapper.toDtoList(items);
        return ResponseEntity.ok(productDtos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getItemById(@PathVariable Long id) {
        Optional<Product> item = inventoryService.getItemById(id);
        return item.map(itemMapper::toDto)
                  .map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/name/{name}")
    public ResponseEntity<ProductDto> getItemByName(@PathVariable String name) {
        Optional<Product> item = inventoryService.getItemByName(name);
        return item.map(itemMapper::toDto)
                  .map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<ProductDto> addItem(@Valid @RequestBody CreateItemRequest request) {
        Product item = itemMapper.toEntity(request);
        Product savedItem = inventoryService.saveItem(item);
        ProductDto productDto = itemMapper.toDto(savedItem);
        return ResponseEntity.ok(productDto);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateItem(@PathVariable Long id, @Valid @RequestBody UpdateItemRequest request) {
        Optional<Product> existingItem = inventoryService.getItemById(id);
        if (existingItem.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product updatedItem = itemMapper.updateEntity(existingItem.get(), request);
        Product savedItem = inventoryService.saveItem(updatedItem);
        ProductDto productDto = itemMapper.toDto(savedItem);
        return ResponseEntity.ok(productDto);
    }

    @PatchMapping("/{id}/price")
    public ResponseEntity<ProductDto> updateItemPrice(@PathVariable Long id, @Valid @RequestBody UpdatePriceRequest request) {
        Optional<Product> existingItem = inventoryService.getItemById(id);
        if (existingItem.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product item = existingItem.get();
        item.setUnitPrice(request.unitPrice());

        Product savedItem = inventoryService.saveItem(item);
        ProductDto productDto = itemMapper.toDto(savedItem);
        return ResponseEntity.ok(productDto);
    }

    @PatchMapping("/{id}/offer")
    public ResponseEntity<ProductDto> updateItemOffer(@PathVariable Long id, @Valid @RequestBody UpdateOfferRequest request) {
        Optional<Product> existingItem = inventoryService.getItemById(id);
        if (existingItem.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product item = existingItem.get();
        item.setOfferQuantity(request.offerQuantity());
        item.setOfferPrice(request.offerPrice());

        Product savedItem = inventoryService.saveItem(item);
        ProductDto productDto = itemMapper.toDto(savedItem);
        return ResponseEntity.ok(productDto);
    }

    @PostMapping("/reload-cache")
    public ResponseEntity<String> reloadCache() {
        inventoryService.reloadCache();
        return ResponseEntity.ok("Cache reloaded successfully");
    }
}
