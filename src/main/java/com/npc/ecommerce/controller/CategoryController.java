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

import com.npc.ecommerce.entity.Category;
import com.npc.ecommerce.service.CategoryService;

@RestController
@RequestMapping("/categories")
public class CategoryController {
 
	 @Autowired
	 private CategoryService categoryService;
	 
	 @PostMapping("/add")	
	 public Category addCategory(@RequestBody Category category) {
		 return categoryService.addCategory(category);
	 } 
	  
	 @GetMapping("/all")
	 public List<Category> getAllCategories() {
		 return categoryService.getAllCategories();
	 }
	 
	 @GetMapping("/{id}")
	 public Category getCategoryById(@PathVariable Long id) {
		  return categoryService.getCategoryById(id);
	 }
	 
	 @PutMapping("/update/{id}")
	 public Category updateCategory(@PathVariable Long id ,@RequestBody  Category c){
		 
           
		  return categoryService.updateCategory(id, c);
		  
	 }
	 
	 @DeleteMapping("/delete/{id}")
	 public String deleteCategory(@PathVariable Long id ) {
		return categoryService.deleteCategory(id);
	 }
}
