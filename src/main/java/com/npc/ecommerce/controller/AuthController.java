package com.npc.ecommerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.npc.ecommerce.dto.LoginRequest;
import com.npc.ecommerce.dto.LoginResponse;
import com.npc.ecommerce.dto.RegisterRequest;
import com.npc.ecommerce.service.AuthService;

import jakarta.validation.Valid;

@RestController
 @RequestMapping("/auth")
public class AuthController {
	
	  @Autowired
	  private AuthService authService;
 
	  @PostMapping("/register")
	  public String register(@Valid @RequestBody RegisterRequest request) {
	      return authService.register(request);
	  }
	  
	  @PostMapping("/login")
	  public LoginResponse login(@Valid  @RequestBody LoginRequest request) {
			
			return authService.login(request);
			
		 }
}
