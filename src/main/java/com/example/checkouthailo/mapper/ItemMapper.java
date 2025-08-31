package com.example.checkouthailo.mapper;

import com.example.checkouthailo.dto.CreateItemRequest;
import com.example.checkouthailo.dto.ItemDto;
import com.example.checkouthailo.dto.UpdateItemRequest;
import com.example.checkouthailo.entity.Item;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ItemMapper {

    public ItemDto toDto(Item item) {
        return new ItemDto(
                item.getId(),
                item.getName(),
                item.getUnitPrice(),
                item.getOfferQuantity(),
                item.getOfferPrice(),
                item.hasOffer()
        );
    }

    public List<ItemDto> toDtoList(List<Item> items) {
        return items.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Item toEntity(CreateItemRequest request) {
        Item item = new Item();
        item.setName(request.name());
        item.setUnitPrice(request.unitPrice());
        item.setOfferQuantity(request.offerQuantity());
        item.setOfferPrice(request.offerPrice());
        return item;
    }

    public Item updateEntity(Item existingItem, UpdateItemRequest request) {
        existingItem.setName(request.name());
        existingItem.setUnitPrice(request.unitPrice());
        existingItem.setOfferQuantity(request.offerQuantity());
        existingItem.setOfferPrice(request.offerPrice());
        return existingItem;
    }
}
