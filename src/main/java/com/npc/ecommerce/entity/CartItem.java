package com.npc.ecommerce.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;


@Entity
public class CartItem {
	
	
	/*
	 * - Users: Evaru add chesaru? → Pradyun
		- Product: Ye product add chesaru? → Samsung Mobile
		- Quantity: Enni add chesaru? → 2
*/

	 @Id
	 @GeneratedValue(strategy = GenerationType.AUTO)
	 private Long id;
	 
	 @NotNull
	 @Min(1)
	 private Integer quantity;
	 
	 @ManyToOne
	 @JoinColumn(name = "user_id" , nullable = false)
	 private Users users;
	 
	 @ManyToOne
	 @JoinColumn(name = "product_id" , nullable = false)
	 private Product product;

	 
	 public Long getId() {
		 return id;
	 }

	 public void setId(Long id) {
		 this.id = id;
	 }

	 public Integer getQuantity() {
		 return quantity;
	 }

	 public void setQuantity(Integer quantity) {
		 this.quantity = quantity;
	 }

	 public Users getUsers() {
		 return users;
	 }

	 public void setUsers(Users users) {
		 this.users = users;
	 }

	 public Product getProduct() {
		 return product;
	 }

	 public void setProduct(Product product) {
		 this.product = product;
	 }

	 public CartItem(Long id, @NotNull @Min(1) Integer quantity, Users users, Product product) {
		super();
		this.id = id;
		this.quantity = quantity;
		this.users = users;
		this.product = product;
	 }

	 public CartItem() {
		super();
		// TODO Auto-generated constructor stub
	 }
}
