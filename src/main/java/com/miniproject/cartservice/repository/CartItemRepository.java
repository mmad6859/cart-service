package com.miniproject.cartservice.repository;

import com.miniproject.cartservice.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

}
