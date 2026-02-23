package com.grocery.ordermanagement.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private Long id;
    private CustomerResponse customer;
    private List<GroceryItemResponse> groceryItems;
    private LocalDateTime orderDate;
    private BigDecimal totalPrice;
}
