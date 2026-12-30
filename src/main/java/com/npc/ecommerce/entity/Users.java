package com.npc.ecommerce.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Users {

	 @Id
	 @GeneratedValue(strategy = GenerationType.AUTO)
	 private Long id;
	 
	 @Column(unique = true, nullable = false)
	 @NotBlank
	 private String username;
	 
	 @Email
	 @NotBlank
	 private String email;
	 
	 @NotBlank
	 @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	 private String password;
	 
	 @NotBlank
	 private String role;

	 public Long getId() {
		 return id;
	 }

	 public void setId(Long id) {
		 this.id = id;
	 }

	 public String getUsername() {
		 return username;
	 }

	 public void setUsername(String username) {
		 this.username = username;
	 }

	 public String getEmail() {
		 return email;
	 }

	 public void setEmail(String email) {
		 this.email = email;
	 }

	 public String getPassword() {
		 return password;
	 }

	 public void setPassword(String password) {
		 this.password = password;
	 }

	 public String getRole() {
		 return role;
	 }

	 public void setRole(String role) {
		 this.role = role;
	 }

	 public Users(Long id, @NotBlank String username, @Email @NotBlank String email, @NotBlank String password,
			@NotBlank String role) {
		super();
		this.id = id;
		this.username = username;
		this.email = email;
		this.password = password;
		this.role = role;
	 }

	 public Users() {
		super();
		// TODO Auto-generated constructor stub
	 }
	 
}
