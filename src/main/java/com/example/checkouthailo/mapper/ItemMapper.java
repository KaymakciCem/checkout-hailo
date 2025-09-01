package com.example.checkouthailo.mapper;

import com.example.checkouthailo.dto.CreateItemRequest;
import com.example.checkouthailo.dto.ProductDto;
import com.example.checkouthailo.dto.UpdateItemRequest;
import com.example.checkouthailo.entity.Product;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ItemMapper {

    public ProductDto toDto(Product item) {
        return new ProductDto(
                item.getId(),
                item.getName(),
                item.getUnitPrice(),
                item.getOfferQuantity(),
                item.getOfferPrice(),
                item.hasOffer()
        );
    }

    public List<ProductDto> toDtoList(List<Product> items) {
        return items.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Product toEntity(CreateItemRequest request) {
        Product item = new Product();
        item.setName(request.name());
        item.setUnitPrice(request.unitPrice());
        item.setOfferQuantity(request.offerQuantity());
        item.setOfferPrice(request.offerPrice());
        return item;
    }

    public Product updateEntity(Product existingItem, UpdateItemRequest request) {
        existingItem.setName(request.name());
        existingItem.setUnitPrice(request.unitPrice());
        existingItem.setOfferQuantity(request.offerQuantity());
        existingItem.setOfferPrice(request.offerPrice());
        return existingItem;
    }
}
