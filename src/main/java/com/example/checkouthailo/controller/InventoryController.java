package com.example.checkouthailo.controller;

import com.example.checkouthailo.api.InventoryApi;
import com.example.checkouthailo.dto.CreateItemRequest;
import com.example.checkouthailo.dto.ItemDto;
import com.example.checkouthailo.dto.UpdateItemRequest;
import com.example.checkouthailo.dto.UpdateOfferRequest;
import com.example.checkouthailo.dto.UpdatePriceRequest;
import com.example.checkouthailo.entity.Item;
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
    public ResponseEntity<List<ItemDto>> getAllItems() {
        List<Item> items = inventoryService.getAllItems();
        List<ItemDto> itemDtos = itemMapper.toDtoList(items);
        return ResponseEntity.ok(itemDtos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ItemDto> getItemById(@PathVariable Long id) {
        Optional<Item> item = inventoryService.getItemById(id);
        return item.map(itemMapper::toDto)
                  .map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/name/{name}")
    public ResponseEntity<ItemDto> getItemByName(@PathVariable String name) {
        Optional<Item> item = inventoryService.getItemByName(name);
        return item.map(itemMapper::toDto)
                  .map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<ItemDto> addItem(@Valid @RequestBody CreateItemRequest request) {
        Item item = itemMapper.toEntity(request);
        Item savedItem = inventoryService.saveItem(item);
        ItemDto itemDto = itemMapper.toDto(savedItem);
        return ResponseEntity.ok(itemDto);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ItemDto> updateItem(@PathVariable Long id, @Valid @RequestBody UpdateItemRequest request) {
        Optional<Item> existingItem = inventoryService.getItemById(id);
        if (existingItem.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Item updatedItem = itemMapper.updateEntity(existingItem.get(), request);
        Item savedItem = inventoryService.saveItem(updatedItem);
        ItemDto itemDto = itemMapper.toDto(savedItem);
        return ResponseEntity.ok(itemDto);
    }

    @PatchMapping("/{id}/price")
    public ResponseEntity<ItemDto> updateItemPrice(@PathVariable Long id, @Valid @RequestBody UpdatePriceRequest request) {
        Optional<Item> existingItem = inventoryService.getItemById(id);
        if (existingItem.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Item item = existingItem.get();
        item.setUnitPrice(request.unitPrice());

        Item savedItem = inventoryService.saveItem(item);
        ItemDto itemDto = itemMapper.toDto(savedItem);
        return ResponseEntity.ok(itemDto);
    }

    @PatchMapping("/{id}/offer")
    public ResponseEntity<ItemDto> updateItemOffer(@PathVariable Long id, @Valid @RequestBody UpdateOfferRequest request) {
        Optional<Item> existingItem = inventoryService.getItemById(id);
        if (existingItem.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Item item = existingItem.get();
        item.setOfferQuantity(request.offerQuantity());
        item.setOfferPrice(request.offerPrice());

        Item savedItem = inventoryService.saveItem(item);
        ItemDto itemDto = itemMapper.toDto(savedItem);
        return ResponseEntity.ok(itemDto);
    }

    @PostMapping("/reload-cache")
    public ResponseEntity<String> reloadCache() {
        inventoryService.reloadCache();
        return ResponseEntity.ok("Cache reloaded successfully");
    }
}
