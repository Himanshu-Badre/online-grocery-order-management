package com.grocery.ordermanagement.mapper;

import com.grocery.ordermanagement.dto.GroceryItemRequest;
import com.grocery.ordermanagement.dto.GroceryItemResponse;
import com.grocery.ordermanagement.entity.GroceryItem;
import org.springframework.stereotype.Component;

@Component
public class GroceryItemMapper {

    public GroceryItem toEntity(GroceryItemRequest request) {
        return GroceryItem.builder()
                .name(request.getName())
                .category(request.getCategory())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .build();
    }

    public GroceryItemResponse toResponse(GroceryItem item) {
        return GroceryItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .category(item.getCategory())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .build();
    }

    public void updateEntityFromRequest(GroceryItemRequest request, GroceryItem item) {
        item.setName(request.getName());
        item.setCategory(request.getCategory());
        item.setPrice(request.getPrice());
        item.setQuantity(request.getQuantity());
    }
}
