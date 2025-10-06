package com.example.demo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
public class ProductController {

	
	@Autowired
	private ProductRepository productRepository;
	
	@GetMapping
	public List<Product> getAll(){
		return productRepository.findAll();
	}
	
	@PostMapping
	public Product addProduct(@RequestBody Product product) {
		return productRepository.save(product);
	}
	
	@GetMapping("/{id}")
	public Product getById(@PathVariable Long id) {
		return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
	}
	
	@PutMapping("/{id}")
	public Product updateProduct(@PathVariable Long id, @RequestBody Product updatedProduct) {
	    Product existing = productRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));

	    existing.setName(updatedProduct.getName());
	    existing.setPrice(updatedProduct.getPrice());
	    existing.setQuantity(updatedProduct.getQuantity());
	    return productRepository.save(existing);
	}

}
