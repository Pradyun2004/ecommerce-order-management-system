package com.npc.ecommerce.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.npc.ecommerce.entity.Category;
import com.npc.ecommerce.entity.Product;
import com.npc.ecommerce.repository.CategoryRepository;
import com.npc.ecommerce.repository.ProductRepository;

@Service
public class ProductService {
	
	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	private CategoryRepository categoryRepository;

	public Product addProduct(Product product){
		 
		Category c = categoryRepository.findById(product.getCategory().getId()).get();
		
		product.setCategory(c);
		
		return productRepository.save(product);
		
		 
		 
	}
	
	public List<Product> getAllProducts(){
		 return productRepository.findAll();
	}
	
	public Product getProductById(Long id){
		return productRepository.findById(id).get();
	}
	
	
	public Product updateProduct(Long id , Product product){
		Product p = productRepository.findById(id).get();
		p.setName(product.getName());
		p.setDescription(product.getDescription());
		p.setPrice(product.getPrice());
		p.setStock(product.getStock());
		
		Category c = categoryRepository.findById(product.getCategory().getId()).get();
		p.setCategory(c);
		
		return productRepository.save(p);
	}
	
	
	public String deleteProduct(Long id){
		productRepository.deleteById(id);
		return "Deleted";
	}
	
	
	
}
