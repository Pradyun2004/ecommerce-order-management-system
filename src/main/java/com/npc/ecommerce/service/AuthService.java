package com.npc.ecommerce.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.npc.ecommerce.dto.LoginRequest;
import com.npc.ecommerce.dto.LoginResponse;
import com.npc.ecommerce.dto.RegisterRequest;
import com.npc.ecommerce.entity.Users;
import com.npc.ecommerce.exception.BusinessException;
import com.npc.ecommerce.repository.UserRepository;
import com.npc.ecommerce.security.JwtService;

@Service
public class AuthService {
 
	 @Autowired
	 private UserRepository userRepository;
	 
	 @Autowired
	 private PasswordEncoder passwordEncoder;
	 
	 @Autowired
	 private AuthenticationManager authenticationManager;
	 
	 @Autowired
	 private JwtService jwtService;
	 
	 public String register(RegisterRequest request) {
		  
		  if(!userRepository.existsByEmail(request.getEmail()) && !userRepository.existsByUsername(request.getUsername())) {
			   
			  Users u = new Users();
			  u.setUsername(request.getUsername());
			  u.setEmail(request.getEmail());
			  u.setPassword(passwordEncoder.encode(request.getPassword()));
			  u.setRole("USER");
			  
			  userRepository.save(u);
		  }
		  else {
			  throw new BusinessException("Username or email already exists");		  }
		  return "Registered successfully";
		  
		  
		  
	 }
	 
	 
	 public LoginResponse login(LoginRequest request) {

		    UsernamePasswordAuthenticationToken authToken =
		        new UsernamePasswordAuthenticationToken(
		            request.getUsername(),
		            request.getPassword());

		    Authentication authentication =
		        authenticationManager.authenticate(authToken);

		    String token =
		        jwtService.generateToken(authentication.getName());

		    Users u = userRepository
		        .findByUsername(authentication.getName())
		        .get();

		    return new LoginResponse(
		        token,
		        u.getId(),
		        u.getUsername(),
		        u.getRole()
		    );
		}
}
