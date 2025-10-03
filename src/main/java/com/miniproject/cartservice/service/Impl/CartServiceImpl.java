package com.miniproject.cartservice.service.Impl;


import com.miniproject.cartservice.dto.CartItemDTO;
import com.miniproject.cartservice.exception.CartAlreadyExistsException;
import com.miniproject.cartservice.exception.CartNotFoundException;
import com.miniproject.cartservice.exception.ProductNotInCartException;
import com.miniproject.cartservice.model.CartItem;
import com.miniproject.cartservice.repository.CartRepository;
import com.miniproject.cartservice.service.CartService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.miniproject.cartservice.dto.CartDTO;
import com.miniproject.cartservice.model.Cart;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.miniproject.cartservice.mapper.CartMapper;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final Logger logger = LoggerFactory.getLogger(CartServiceImpl.class);

    private final CartRepository cartRepository;
    private final CartMapper cartMapper;

    @Override
    public CartDTO create(Long userId) {
        logger.info("Creating empty cart for user {}", userId);
        if (cartRepository.existsByUserId(userId)) {
            logger.warn("User {} already has a cart", userId);
            throw new CartAlreadyExistsException("User " + userId + " already has a cart.");
        }
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setItems(new ArrayList<>());
        Cart saved = cartRepository.save(cart);
        logger.info("Created cart with id {} for user {}", saved.getId(), userId);
        return cartMapper.toDTO(saved);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            logger.info("No cart found for user {}, creating a new one", userId);
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setItems(new ArrayList<>());
            return cartRepository.save(cart);
        });
    }

    @Override
    public CartDTO addItemToCart(Long userId, @NotNull CartItemDTO itemDTO) {
        logger.info("Adding item {} to cart for user {}", itemDTO.getProductId(), userId);
        Cart cart = getOrCreateCart(userId);

        List<CartItem> items = cart.getItems();
        // Check if item exists
        Optional<CartItem> existingItem = items.stream()
                .filter(i -> itemDTO.getProductId().equals(i.getProductId()))
                .findFirst();
        if (existingItem.isPresent()) {
            // If exists, just update quantity
            CartItem existing = existingItem.get();
            existing.setQuantity(existing.getQuantity() + itemDTO.getQuantity());
            logger.info("Updated quantity of product {} to {}", itemDTO.getProductId(), existing.getQuantity());
        } else {
            // If not, add new item
            items.add(cartMapper.toItemEntity(itemDTO));
            logger.info("Added new product {} to cart", itemDTO.getProductId());
        }
        cart.setItems(items);
        return saveAndReturnDTO(cart, userId);
    }

    @Override
    public CartDTO removeItemFromCart(Long userId, Long productId) {
        logger.info("Removing product {} from cart for user {}", productId, userId);
        Cart cart = findCartOrThrow(userId);

        CartItem targetItem = findCartItemOrThrow(cart, userId, productId);
        cart.getItems().remove(targetItem);

        Cart updated = cartRepository.save(cart);
        logger.info("Product {} removed from cart for user {}", productId, userId);
        return cartMapper.toDTO(updated);
    }

    @Override
    public CartDTO updateItemQuantity(Long userId, Long productId, int quantity) {
        logger.info("Updating quantity of product {} by {} in cart for user {}", productId, quantity, userId);
        Cart cart = findCartOrThrow(userId);

        CartItem targetItem = findCartItemOrThrow(cart, userId, productId);

        int updatedQuantity = targetItem.getQuantity() + quantity;

        if (updatedQuantity <= 0) {
            // Remove item if final quantity is zero or less
            cart.getItems().remove(targetItem);
            logger.info("Removed product {} from cart because updated quantity is {}", productId, updatedQuantity);

        } else {
            // Otherwise, update with new quantity
            targetItem.setQuantity(updatedQuantity);
            logger.info("Updated product {} quantity to {}", productId, updatedQuantity);

        }

        return saveAndReturnDTO(cart, userId);
    }

    @Override
    public void delete(Long userId) {
        logger.info("Clearing cart for user {}", userId);
        Cart cart = findCartOrThrow(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
        logger.info("Cart cleared for user {}", userId);
    }

    @Override
    public CartDTO getById(Long userId) {
        logger.info("Fetching cart for user {}", userId);
        return cartMapper.toDTO(findCartOrThrow(userId));
    }

    private Cart findCartOrThrow(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    logger.warn("Cart not found for user {}", userId);
                    return new CartNotFoundException("Cart not found for user " + userId);
                });
    }

    private CartItem findCartItemOrThrow(@NotNull Cart cart, Long userId, Long productId) {
        return cart.getItems().stream()
                .filter(i -> Objects.equals(i.getProductId(), productId))
                .findFirst()
                .orElseThrow(() -> {
                    logger.warn("Product {} not found in cart for user {}", productId, userId);
                    return new ProductNotInCartException("Product not found in cart: " + productId);
                });
    }

    private CartDTO saveAndReturnDTO(Cart cart, Long userId) {
        Cart updated = cartRepository.save(cart);
        logger.info("Cart updated for user {}", userId);
        return cartMapper.toDTO(updated);
    }

}
