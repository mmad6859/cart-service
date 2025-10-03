package com.miniproject.cartservice.repository;

import com.miniproject.cartservice.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUserId(Long userId);
    boolean existsByUserId(Long userId);

}

