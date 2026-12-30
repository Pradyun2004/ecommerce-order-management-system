package com.npc.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.npc.ecommerce.entity.CartItem;

public interface CartItemRepository
        extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUsersId(Long id);

    Optional<CartItem> findByUsersIdAndProductId(
            Long userId, Long productId);
}