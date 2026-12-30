package com.npc.ecommerce.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.npc.ecommerce.entity.Orders;
import com.npc.ecommerce.entity.Payment;
import com.npc.ecommerce.exception.BusinessException;
import com.npc.ecommerce.repository.OrderRepository;
import com.npc.ecommerce.repository.PaymentRepository;
import com.npc.ecommerce.security.OwnershipService;

import jakarta.transaction.Transactional;

@Service
public class PaymentService {
 
	  @Autowired
	  private PaymentRepository paymentRepository;
	  
	  @Autowired
	  private OrderRepository orderRepository;
	  
	  @Autowired
	  private OwnershipService ownershipService;
	  
	  
	  @Transactional
	  public Payment makePayment(Long orderId, String paymentMethod) {

	      Orders o = orderRepository.findById(orderId).get();

	      ownershipService.checkOwnership(o.getUsers().getId());

	      Payment p = new Payment();

	      if (o.getStatus().equals("PLACED")) {

	          Optional<Payment> payment =
	                  paymentRepository.findByOrdersId(orderId);

	          if (payment.isPresent()) {
	        	  throw new BusinessException("Payment already exists for this order");

	          } else {

	              p.setOrders(o);
	              p.setAmount(o.getTotalAmount());
	              p.setPaymentDate(LocalDateTime.now());

	              if ("COD".equals(paymentMethod)) {

	                  p.setPaymentMethod(paymentMethod);
	                  p.setPaymentStatus("PENDING");

	              } else if ("ONLINE".equals(paymentMethod)) {

	                  p.setPaymentMethod(paymentMethod);
	                  p.setPaymentStatus("SUCCESS");
	                  p.setTransactionId(UUID.randomUUID().toString());

	              } else {

	                  throw new RuntimeException(
	                          "Available payment methods: COD and ONLINE");
	              }
	          }

	      } else {

	          throw new RuntimeException(
	                  "Order is not eligible for payment");
	      }

	      return paymentRepository.save(p);
	  }
	  
	  public Optional<Payment> getPaymentByOrderId(Long orderId) {

		    Orders o = orderRepository.findById(orderId).get();

		    ownershipService.checkOwnershipOrAdmin(
		            o.getUsers().getId());

		    return paymentRepository.findByOrdersId(orderId);
		}
	  
	  public List<Payment> getAllPayments() {
		  return paymentRepository.findAll();
	  }
	  
	  @Transactional
	  public void updatePaymentStatus(Long id, String status) {

	      Payment p = paymentRepository.findById(id).get();

	      if ("COD".equals(p.getPaymentMethod()) &&
	          "PENDING".equals(p.getPaymentStatus()) &&
	          "SUCCESS".equals(status) &&
	          "DELIVERED".equals(p.getOrders().getStatus())) {

	          p.setPaymentStatus("SUCCESS");

	          paymentRepository.save(p);

	      } else {

	          throw new BusinessException(
	              "Invalid payment status transition");
	      }
	  }
}
