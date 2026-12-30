package com.npc.ecommerce.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.npc.ecommerce.entity.Users;
import com.npc.ecommerce.repository.UserRepository;

@Service
public class UserService {
	
	@Autowired
	private UserRepository userRepository;

	 public Users addUser(Users users){
		 
		 return userRepository.save(users);
	 }
	 
	 public List<Users> getAllUsers() {
		 
		return userRepository.findAll();
	 }
	 
	 public Users getUserById(Long id) {
		  
		   return userRepository.findById(id).get();
	 }
	 
	 public Users updateUser(Long id , Users users) {
		  
		   Users u = userRepository.findById(id).get();
		   u.setUsername(users.getUsername());
		   u.setEmail(users.getEmail());
		   u.setPassword(users.getPassword());
		   u.setRole(users.getRole());
		   
		   return userRepository.save(u);
	 }
	 
	 public String deleteUser(Long id) {
		 userRepository.deleteById(id);
		 
		 return "Deleted";
	 }
}
