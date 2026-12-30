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

import com.npc.ecommerce.entity.Users;
import com.npc.ecommerce.service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

	 @Autowired
	 private UserService userService;

	 @PostMapping("/add")
	 public Users addUser(@RequestBody Users users){
		 
		 return userService.addUser(users);
	 }
	 
	 @GetMapping("/all")
	 public List<Users> getAllUsers() {
		 
		return userService.getAllUsers();
	 }
	 
	 @GetMapping("/{id}")
	 public Users getUserById(@PathVariable Long id) {
		  
		   return userService.getUserById(id);
	 }
	 
	 @PutMapping("/update/{id}")
	 public Users updateUser(@PathVariable Long id , @RequestBody Users users) {
		  
		  return userService.updateUser(id, users);
	 }
	 
	 @DeleteMapping("/delete/{id}")
	 public String deleteUser(@PathVariable Long id) {
		
		 return userService.deleteUser(id);
	 }
}
