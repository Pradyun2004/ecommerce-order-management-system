package com.npc.ecommerce.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.npc.ecommerce.entity.CartItem;
import com.npc.ecommerce.service.CartItemService;

@RestController
@RequestMapping("/cart")
public class CartItemController {
	
	@Autowired
	private CartItemService cartItemService;

	 @PostMapping("/add")
	public CartItem addToCart( @RequestBody CartItem cartItem){
		 
		  
		   return cartItemService.addToCart(cartItem);
		   
	 }
	 
	 @GetMapping("/user/{userId}")
	 public List<CartItem> getCartByUserId(@PathVariable Long userId) {

		  return cartItemService.getCartByUserId(userId);
	 }
	 
	 @PutMapping("/update/{id}")
	 public CartItem updateQuantity(@PathVariable Long id, Integer quantity) {
	
		 return cartItemService.updateQuantity(id, quantity);
	 }
	 
	 @DeleteMapping("/remove/{id}")
	 public void removeFromCart(@PathVariable Long id){
		 
		   
		    cartItemService.removeFromCart(id);
	 }
	 
	 @DeleteMapping("/clear/{userId}")
	 public void clearCart(@PathVariable Long userId){
		 
		  
		   cartItemService.clearCart(userId);
	 }
}
