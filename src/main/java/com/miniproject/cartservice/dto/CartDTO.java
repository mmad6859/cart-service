package com.miniproject.cartservice.dto;

import jakarta.persistence.Id;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
public class CartDTO {

    private Long id;

    @Positive(message = "Invalid User ID")
    private Long userId;

    private List<CartItemDTO> items;

}
