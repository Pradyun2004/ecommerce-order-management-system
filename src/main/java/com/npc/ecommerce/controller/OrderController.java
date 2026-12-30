package com.npc.ecommerce.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.npc.ecommerce.entity.OrderItem;
import com.npc.ecommerce.entity.Orders;
import com.npc.ecommerce.service.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderController {

	 @Autowired 
	 private OrderService orderService;
	 
	 @PostMapping("/place/{userId}")
     public Orders placeOrder(@PathVariable Long userId) {
    	 
 	   
 	   
 	   return orderService.placeOrder(userId);
 	   
 }
	 
	 @GetMapping("/{id}")
	public Optional<Orders> getOrderById(@PathVariable Long id)	{
			 return orderService.getOrderById(id);	
	}
	 
	 @GetMapping("/user/{userId}")
	public List<Orders> getOrdersByUserId(@PathVariable Long userId)	 {
		  return orderService.getOrdersByUserId(userId);
	}
	 
	 @GetMapping("/all")
	public List<Orders> getAllOrders()	{
		  return orderService.getAllOrders();
	}
	 
	 @PutMapping("/status/{id}")
	public String updateOrderStatus(@PathVariable Long id , @RequestParam String status)	{
		
		return orderService.updateOrderStatus(id, status);
		
		
	  
	}
	
	@PutMapping("/cancel/{id}")
	public String cancelOrder(@PathVariable Long id ){
		  
		return orderService.cancelOrder(id);
		 
		  
		  
	}
	
	@GetMapping("/items/{orderId}")
	public List<OrderItem> getOrderItemsByOrderId(@PathVariable Long orderId) {
		return orderService.getOrderItemsByOrderId(orderId);
}
}
