package com.npc.ecommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.npc.ecommerce.entity.Orders;

@Repository
public interface OrderRepository extends JpaRepository<Orders, Long> {

	List<Orders> findByUsersId(Long userId);
}
