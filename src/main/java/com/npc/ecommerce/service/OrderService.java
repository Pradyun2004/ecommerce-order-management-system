package com.npc.ecommerce.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.npc.ecommerce.entity.CartItem;
import com.npc.ecommerce.entity.OrderItem;
import com.npc.ecommerce.entity.Orders;
import com.npc.ecommerce.entity.Payment;
import com.npc.ecommerce.entity.Product;
import com.npc.ecommerce.entity.Users;
import com.npc.ecommerce.exception.BusinessException;
import com.npc.ecommerce.repository.CartItemRepository;
import com.npc.ecommerce.repository.OrderItemRepository;
import com.npc.ecommerce.repository.OrderRepository;
import com.npc.ecommerce.repository.PaymentRepository;
import com.npc.ecommerce.repository.ProductRepository;
import com.npc.ecommerce.repository.UserRepository;
import com.npc.ecommerce.security.OwnershipService;

import jakarta.transaction.Transactional;

@Service
public class OrderService {
	
	   @Autowired
	    private OrderRepository orderRepository;

	    @Autowired
	    private OrderItemRepository orderItemRepository;

	    @Autowired
	    private CartItemRepository cartItemRepository;

	    @Autowired
	    private ProductRepository productRepository;

	    @Autowired
	    private UserRepository userRepository;
	    
	    //Cart → Stock Validation → Total Amount → Order Creation → OrderItems Creation → Stock Reduction → Cart Clearing → Order Confirmation.
	    
	    @Autowired
	    private OwnershipService ownershipService; 
	    
	    @Autowired
	    private PaymentRepository paymentRepository;
	    
	    
	    @Transactional
	    public Orders placeOrder(Long userId) {

	        ownershipService.checkOwnership(userId);

	        Users u = userRepository.findById(userId).get();

	        List<CartItem> cartItems =
	                cartItemRepository.findByUsersId(userId);

	        if (cartItems.isEmpty()) {
	            throw new RuntimeException(
	                    "Please add products to cart before placing an order");
	        }

	        BigDecimal total = BigDecimal.ZERO;

	        for (CartItem c : cartItems) {

	            if (c.getQuantity() > c.getProduct().getStock()) {
	                throw new RuntimeException("Stock not available");
	            }

	            BigDecimal subTotal = c.getProduct().getPrice()
	                    .multiply(BigDecimal.valueOf(c.getQuantity()));

	            total = total.add(subTotal);
	        }

	        Orders order = new Orders();

	        order.setOrderDate(LocalDateTime.now());
	        order.setTotalAmount(total);
	        order.setUsers(u);
	        order.setStatus("PLACED");

	        Orders savedOrder = orderRepository.save(order);

	        for (CartItem c : cartItems) {

	            OrderItem item = new OrderItem();

	            item.setOrders(savedOrder);
	            item.setProduct(c.getProduct());
	            item.setQuantity(c.getQuantity());
	            item.setPrice(c.getProduct().getPrice());

	            orderItemRepository.save(item);

	            Product p = c.getProduct();

	            Integer availbleStock = p.getStock();
	            Integer orderQuantity = c.getQuantity();

	            if (orderQuantity < 1 || orderQuantity > availbleStock) {
	                throw new RuntimeException("Invalid quantity or insufficient stock");
	            }

	            p.setStock(availbleStock - orderQuantity);

	            productRepository.save(p);
	        }

	        cartItemRepository.deleteAll(cartItems);

	        return savedOrder;
	    }


	    public Optional<Orders> getOrderById(Long id) {

	        Optional<Orders> order = orderRepository.findById(id);

	        if (order.isPresent()) {

	            ownershipService.checkOwnershipOrAdmin(
	                    order.get().getUsers().getId());
	        }

	        return order;
	    }


	    public List<Orders> getOrdersByUserId(Long userId) {

	        ownershipService.checkOwnership(userId);

	        return orderRepository.findByUsersId(userId);
	    }


	    public List<Orders> getAllOrders() {

	        return orderRepository.findAll();
	    }


	    @Transactional
	    public String updateOrderStatus(Long id, String status) {

	        Orders o = orderRepository.findById(id).get();

	        String currentStatus = o.getStatus();

	        if ("PLACED".equals(currentStatus) &&
	            "SHIPPED".equals(status)) {

	            Payment payment = paymentRepository.findByOrdersId(id)
	                .orElseThrow(() ->
	                    new BusinessException("Payment method not selected"));

	            boolean validPayment =
	                ("COD".equals(payment.getPaymentMethod()) &&
	                 "PENDING".equals(payment.getPaymentStatus()))
	                ||
	                ("ONLINE".equals(payment.getPaymentMethod()) &&
	                 "SUCCESS".equals(payment.getPaymentStatus()));

	            if (!validPayment) {
	                throw new BusinessException("Payment is not eligible");
	            }

	            o.setStatus("SHIPPED");

	        } else if ("SHIPPED".equals(currentStatus) &&
	                   "DELIVERED".equals(status)) {

	            o.setStatus("DELIVERED");

	        } else {

	            throw new BusinessException(
	                "Invalid order status transition");
	        }

	        orderRepository.save(o);

	        return "Updated";
	    }


	    @Transactional
	    public String cancelOrder(Long id) {

	        Orders o = orderRepository.findById(id).get();

	        ownershipService.checkOwnership(o.getUsers().getId());

	        if (!"PLACED".equals(o.getStatus())) {
	            throw new BusinessException("Order cannot be cancelled");
	        }

	        Optional<Payment> payment =
	            paymentRepository.findByOrdersId(id);

	        if (payment.isPresent()) {

	            Payment p = payment.get();

	            if ("SUCCESS".equals(p.getPaymentStatus())) {

	                throw new BusinessException(
	                    "Paid orders require refund processing");
	            }

	            p.setPaymentStatus("CANCELLED");

	            paymentRepository.save(p);
	        }

	        List<OrderItem> orderItems =
	            orderItemRepository.findByOrdersId(id);

	        for (OrderItem item : orderItems) {

	            Product p = item.getProduct();

	            p.setStock(p.getStock() + item.getQuantity());

	            productRepository.save(p);
	        }

	        o.setStatus("CANCELLED");

	        orderRepository.save(o);

	        return "Order cancelled successfully";
	    }


	    public List<OrderItem> getOrderItemsByOrderId(Long orderId) {

	        Orders o = orderRepository.findById(orderId).get();

	        ownershipService.checkOwnershipOrAdmin(
	                o.getUsers().getId());

	        return orderItemRepository.findByOrdersId(orderId);
	    }
}


/**
 * Method         					Purpose
placeOrder()	      			Cart items ni order ga convert cheyyadam
getOrderById()					Particular order details chudadam
getOrdersByUserId()				User order history chudadam
getAllOrders()					Admin anni orders chudadam
updateOrderStatus()				Order status update cheyyadam
cancelOrder()					Order cancel chesi stock restore cheyyadam
/
 */