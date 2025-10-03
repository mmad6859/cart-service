package com.miniproject.cartservice.service;

import com.miniproject.cartservice.dto.CartDTO;
import com.miniproject.cartservice.dto.CartItemDTO;


public interface CartService extends CrudService<CartDTO, Long> {

    CartDTO addItemToCart(Long userId, CartItemDTO itemDTO);
    CartDTO removeItemFromCart(Long userId, Long productId);
    CartDTO updateItemQuantity(Long userId, Long productId, int quantity);
}
