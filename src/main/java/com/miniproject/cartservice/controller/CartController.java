package com.miniproject.cartservice.controller;

import com.miniproject.cartservice.dto.CartDTO;
import com.miniproject.cartservice.dto.CartItemDTO;
import com.miniproject.cartservice.service.CartService;
import com.miniproject.cartservice.service.CrudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/carts")
@Tag(name = "Cart Service", description = "Operations for managing carts")
public class CartController extends AbstractCrudController<CartDTO, Long> {

    private final CartService cartService;

    private static final Logger logger = LoggerFactory.getLogger(CartController.class);


    @Override
    protected CrudService<CartDTO, Long> getService() {
        return cartService;
    }

    @Override
    @GetMapping("/{userId}")
    @Operation(
            summary = "Get Cart for User",
            description = "Fetches the cart for a given user. If the cart does not exist, an exception is thrown."
    )
    public ResponseEntity<CartDTO> getById(@PathVariable  Long userId) {
        logger.info("Fetching cart for user {}", userId);
        CartDTO cart = cartService.getById(userId);
        logger.info("Cart retrieved for user {}", userId);
        return ResponseEntity.ok(cart);
    }

    @Override
    @PostMapping("/{userId}")
    @Operation(
            summary = "Create Empty Cart",
            description = "Creates a new empty cart for a user. This is usually called when a user logs in or starts shopping for the first time."
    )
    public ResponseEntity<CartDTO> create(@PathVariable Long userId) {
        logger.info("Creating empty cart for user {}", userId);
        CartDTO cart = cartService.create(userId);
        return new ResponseEntity<>(cart, HttpStatus.CREATED);
    }


    @Override
    @DeleteMapping("/{userId}")
    @Operation(
            summary = "Clear Cart",
            description = "Removes all items from the user's cart. Throws an exception if the cart does not exist."
    )
    public ResponseEntity<Void> delete(@PathVariable Long userId) {
        logger.info("Clearing cart for user {}", userId);
        cartService.delete(userId);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/{userId}/items")
    @Operation(
            summary = "Add Item to Cart",
            description = "Adds an item to the user's cart. If the cart does not exist, it will be automatically created before adding the item."
    )
    public ResponseEntity<CartDTO> addItemToCart(
            @PathVariable Long userId,
            @RequestBody @NotNull @Valid CartItemDTO cartItemDTO) {
        logger.info("Adding item {} to cart for user {}", cartItemDTO.getProductId(), userId);
        CartDTO cart = cartService.addItemToCart(userId, cartItemDTO);
        return ResponseEntity.ok(cart);
    }

    // Update item quantity
    @PutMapping("/{userId}/items/{productId}")
    @Operation(
            summary = "Update Item Quantity",
            description = "Updates the quantity of a specific product in the user's cart. If quantity is zero or less, the item is removed. Throws an exception if the product is not in the cart."
    )
    public ResponseEntity<CartDTO> updateItemQuantity(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestParam int quantity) {
        logger.info("Updating quantity of product {} by {} in cart for user {}", productId, quantity, userId);
        CartDTO cart = cartService.updateItemQuantity(userId, productId, quantity);
        return ResponseEntity.ok(cart);
    }

    // Remove item from cart
    @DeleteMapping("/{userId}/items/{productId}")
    @Operation(
            summary = "Remove Item from Cart",
            description = "Removes a specific product from the user's cart. If the product is not found in the cart, an exception is thrown."
    )
    public ResponseEntity<CartDTO> removeItemFromCart(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        logger.info("Removing product {} from cart for user {}", productId, userId);
        CartDTO cart = cartService.removeItemFromCart(userId, productId);
        return ResponseEntity.ok(cart);
    }

}
