package com.npc.ecommerce.service;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.npc.ecommerce.entity.Category;
import com.npc.ecommerce.repository.CategoryRepository;

@Service
public class CategoryService {
	
	 @Autowired
	 private CategoryRepository categoryRepository;

	 public Category addCategory(Category category) {
		 return categoryRepository.save(category);
	 } 
	  
	 public List<Category> getAllCategories() {
		 return categoryRepository.findAll(); 
	 }
	 
	 public Category getCategoryById(Long id) {
		  return categoryRepository.findById(id).get();
	 }
	 
	 public Category updateCategory(Long id , Category c){
		  Category category = categoryRepository.findById(id).get();
		  category.setName(c.getName());
		  category.setDescription(c.getDescription());
           
		  return categoryRepository.save(category); 
		  
	 }
	 
	 public String deleteCategory(Long id ) {
		 categoryRepository.deleteById(id);
		 return "Added";
	 }
}
