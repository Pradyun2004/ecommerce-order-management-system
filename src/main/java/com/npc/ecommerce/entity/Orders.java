package com.npc.ecommerce.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Orders{
	
	@Id

	@GeneratedValue(strategy = GenerationType.IDENTITY)

	private Long id;

	@ManyToOne

	@JoinColumn(name = "users_id")

	private Users users;

	private BigDecimal totalAmount;

	private String status;

	private LocalDateTime orderDate;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Users getUsers() {
		return users;
	}

	public void setUsers(Users users) {
		this.users = users;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDateTime orderDate) {
		this.orderDate = orderDate;
	}

	public Orders(Long id, Users users, BigDecimal totalAmount, String status, LocalDateTime orderDate) {
		super();
		this.id = id;
		this.users = users;
		this.totalAmount = totalAmount;
		this.status = status;
		this.orderDate = orderDate;
	}

	public Orders() {
		super();
		// TODO Auto-generated constructor stub
	} 

}




/*
 * Required fields:
Field	       Data type	Purpose
------        -----------   ---------
id	            Long	    Unique Order ID
users	       Users	    Evaru order chesaru
totalAmount	  BigDecimal	Complete order amount
status       	String	    PLACED, SHIPPED, DELIVERED, CANCELLED
orderDate	 LocalDateTime	Eppudu order chesaru
*/
// */