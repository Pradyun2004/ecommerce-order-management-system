package com.npc.ecommerce.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
public class Product {

	 @Id
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
	 private Long id;
	 
	 @Column(nullable = false)
	 @NotBlank
	 private String name;
	 
	 private String description;
	 
	 @NotNull
	 @Positive
	 private BigDecimal price;
	 
	 @NotNull
	 @Min(0)
	 private Integer stock;
	 
	 @ManyToOne
	 @JoinColumn(name = "category_id", nullable = false)
	 private  Category category;

	 public Long getId() {
		 return id;
	 }

	 public void setId(Long id) {
		 this.id = id;
	 }

	 public String getName() {
		 return name;
	 }

	 public void setName(String name) {
		 this.name = name;
	 }

	 public String getDescription() {
		 return description;
	 }

	 public void setDescription(String description) {
		 this.description = description;
	 }

	 public BigDecimal getPrice() {
		 return price;
	 }

	 public void setPrice(BigDecimal price) {
		 this.price = price;
	 }

	 public Integer getStock() {
		 return stock;
	 }

	 public void setStock(Integer stock) {
		 this.stock = stock;
	 }

	 public Category getCategory() {
		 return category;
	 }

	 public void setCategory(Category category) {
		 this.category = category;
	 }

	 public Product(Long id, @NotBlank String name, String description, @NotNull @Positive BigDecimal price,
			@NotNull @Min(0) Integer stock, Category category) {
		super();
		this.id = id;
		this.name = name;
		this.description = description;
		this.price = price;
		this.stock = stock;
		this.category = category;
	 }

	 public Product() {
		super();
		// TODO Auto-generated constructor stub
	 }
}
