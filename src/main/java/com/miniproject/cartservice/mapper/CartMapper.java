package com.miniproject.cartservice.mapper;

import com.miniproject.cartservice.dto.CartDTO;
import com.miniproject.cartservice.dto.CartItemDTO;
import com.miniproject.cartservice.model.Cart;
import com.miniproject.cartservice.model.CartItem;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CartMapper {

    CartDTO toDTO(Cart cart);

    Cart toEntity(CartDTO cartDTO);

    CartItemDTO toItemDTO(CartItem item);

    CartItem toItemEntity(CartItemDTO dto);

    List<CartItemDTO> toItemDTOList(List<CartItem> items);

    List<CartItem> toItemEntityList(List<CartItemDTO> dtos);

    default CartDTO mapCartWithItems(Cart cart) {
        if (cart == null) {
            return null;
        }
        CartDTO dto = toDTO(cart);
        dto.setItems(toItemDTOList(cart.getItems()));
        return dto;
    }


}
