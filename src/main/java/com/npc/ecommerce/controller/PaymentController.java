package com.npc.ecommerce.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.npc.ecommerce.entity.Payment;
import com.npc.ecommerce.service.PaymentService;

@RestController
@RequestMapping("/payments")
public class PaymentController {
	
	@Autowired
	private PaymentService paymentService;
 
	 @PostMapping("/make/{orderId}")
	  public Payment makePayment(@PathVariable Long orderId, @RequestParam String paymentMethod) {
		  
		   
		   return paymentService.makePayment(orderId, paymentMethod);
	  }
	  
	 @GetMapping("/order/{orderId}")
	  public Optional<Payment> getPaymentByOrderId(@PathVariable Long orderId) {
		   
		  return paymentService.getPaymentByOrderId(orderId);
		    
	  }
	  
	 @GetMapping("/all")
	  public List<Payment> getAllPayments() {
		  return paymentService.getAllPayments();
	  }
	  
	 @PutMapping("/status/{id}")
	  public String updatePaymentStatus(@PathVariable Long id, @RequestParam String status) {
		  
		  paymentService.updatePaymentStatus(id, status);
		  
		  return "Payment status updated successfully";	
		  
		 
	  }
}

