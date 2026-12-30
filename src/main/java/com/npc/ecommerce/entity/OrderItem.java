package com.npc.ecommerce.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class OrderItem {

	
	  @Id
	  @GeneratedValue(strategy = GenerationType.IDENTITY)
	  private Long id;
	  
	  @ManyToOne
	  @JoinColumn(name = "order_id")
	  private Orders orders;
	  
	  @ManyToOne
	  @JoinColumn(name = "product_id")
	  
	  private Product product;
	  private Integer quantity;
	  private BigDecimal price;
	  
	  
	  
	  
	  public Long getId() {
		  return id;
	  }
	  public void setId(Long id) {
		  this.id = id;
	  }
	  public Orders getOrders() {
		  return orders;
	  }
	  public void setOrders(Orders orders) {
		  this.orders = orders;
	  }
	  public Product getProduct() {
		  return product;
	  }
	  public void setProduct(Product product) {
		  this.product = product;
	  }
	  public Integer getQuantity() {
		  return quantity;
	  }
	  public void setQuantity(Integer quantity) {
		  this.quantity = quantity;
	  }
	  public BigDecimal getPrice() {
		  return price;
	  }
	  public void setPrice(BigDecimal price) {
		  this.price = price;
	  }
	  public OrderItem(Long id, Orders orders, Product product, Integer quantity, BigDecimal price) {
		super();
		this.id = id;
		this.orders = orders;
		this.product = product;
		this.quantity = quantity;
		this.price = price;
	  }
	  public OrderItem() {
		super();
		// TODO Auto-generated constructor stub
	  }
}
