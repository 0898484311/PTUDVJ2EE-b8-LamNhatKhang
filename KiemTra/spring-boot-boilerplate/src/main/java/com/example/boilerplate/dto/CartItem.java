package com.example.boilerplate.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Long id;
    private String name;
    private String image;
    private Double price;
    private Integer quantity;

    public Double getSubtotal() {
        return (price != null ? price : 0) * (quantity != null ? quantity : 0);
    }
}
