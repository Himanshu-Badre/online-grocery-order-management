package com.grocery.ordermanagement.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroceryItemResponse {

    private Long id;
    private String name;
    private String category;
    private BigDecimal price;
    private Integer quantity;
}
