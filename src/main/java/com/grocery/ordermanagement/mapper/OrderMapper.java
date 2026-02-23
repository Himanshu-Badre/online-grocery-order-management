package com.grocery.ordermanagement.mapper;

import com.grocery.ordermanagement.dto.OrderResponse;
import com.grocery.ordermanagement.entity.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final CustomerMapper customerMapper;
    private final GroceryItemMapper groceryItemMapper;

    public OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customer(customerMapper.toResponse(order.getCustomer()))
                .groceryItems(order.getGroceryItems().stream()
                        .map(groceryItemMapper::toResponse)
                        .collect(Collectors.toList()))
                .orderDate(order.getOrderDate())
                .totalPrice(order.getTotalPrice())
                .build();
    }
}
