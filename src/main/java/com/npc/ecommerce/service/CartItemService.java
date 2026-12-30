package com.npc.ecommerce.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.npc.ecommerce.entity.CartItem;
import com.npc.ecommerce.entity.Product;
import com.npc.ecommerce.entity.Users;
import com.npc.ecommerce.exception.BusinessException;
import com.npc.ecommerce.repository.CartItemRepository;
import com.npc.ecommerce.repository.ProductRepository;
import com.npc.ecommerce.repository.UserRepository;
import com.npc.ecommerce.security.OwnershipService;

import jakarta.transaction.Transactional;

@Service
public class CartItemService {
	
	  @Autowired
	  private ProductRepository productRepository;
	  
	  @Autowired
	  private UserRepository userRepository;
	  
	  @Autowired
	  private CartItemRepository cartItemRepository;
	  
	  @Autowired
	  private OwnershipService ownershipService;
	  
	  @Transactional
	  public CartItem addToCart(CartItem cartItem) {

	      if (cartItem.getUsers() == null ||
	          cartItem.getUsers().getId() == null ||
	          cartItem.getProduct() == null ||
	          cartItem.getProduct().getId() == null) {

	          throw new BusinessException("User and product are required");
	      }

	      Long userId = cartItem.getUsers().getId();
	      Long productId = cartItem.getProduct().getId();

	      ownershipService.checkOwnership(userId);

	      Users u = userRepository.findById(userId).get();

	      Product p = productRepository.findById(productId).get();

	      Integer quantity = cartItem.getQuantity();

	      if (quantity == null || quantity < 1 ||
	          quantity > p.getStock()) {

	          throw new BusinessException("Invalid quantity");
	      }

	      Optional<CartItem> existing =
	          cartItemRepository.findByUsersIdAndProductId(
	              userId, productId);

	      if (existing.isPresent()) {

	          CartItem c = existing.get();

	          long totalQuantity = (long) c.getQuantity() + quantity;

	          if (totalQuantity > p.getStock()) {
	              throw new BusinessException("Insufficient stock");
	          }

	          c.setQuantity((int) totalQuantity);

	          return cartItemRepository.save(c);
	      }

	      cartItem.setId(null);
	      cartItem.setUsers(u);
	      cartItem.setProduct(p);

	      return cartItemRepository.save(cartItem);
	  }


		public List<CartItem> getCartByUserId(Long userId) {

		    ownershipService.checkOwnership(userId);

		    return cartItemRepository.findByUsersId(userId);
		}


		public CartItem updateQuantity(Long id, Integer quantity) {

		    CartItem c = cartItemRepository.findById(id).get();

		    ownershipService.checkOwnership(c.getUsers().getId());

		    Integer stock = c.getProduct().getStock();

		    if (quantity == null || quantity < 1 || quantity > stock) {
		    	throw new BusinessException("Invalid quantity");
		    }

		    c.setQuantity(quantity);

		    return cartItemRepository.save(c);
		}


		public void removeFromCart(Long id) {

		    CartItem c = cartItemRepository.findById(id).get();

		    ownershipService.checkOwnership(c.getUsers().getId());

		    cartItemRepository.delete(c);
		}


		public void clearCart(Long id) {

		    ownershipService.checkOwnership(id);

		    cartItemRepository.deleteAll(
		            cartItemRepository.findByUsersId(id));
		}
}



/*
 * 
			 * 1. cartItem.getUsers()
			Request lo unna Users object ni retrieve chesthundhi.
			{
			    "id": 1
			}
			
			
			2. cartItem.getUsers().getId()
			Aa Users object nunchi ID ni retrieve chesthundhi.
			
			Result: 1
			3. userRepository.findById(1)
			Database lo Users table ki velli ID 1 unna user ni search chesthundhi.
			id	username	email	role
			1	pradyun	pradyun@example.com	USER
			Ee method Optional<Users> return chesthundhi.
			
			
			4. .get()
			Optional lopala unna Users object ni bayataki teesthundhi.
			
			
			5. Users u = ...
			Database nunchi retrieve chesina complete Users object ni u variable lo store chesthunnam.
 * 
 * 
 * 
 * 
 */
