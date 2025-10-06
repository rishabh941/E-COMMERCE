package com.example.demo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

	 @Autowired
	    private OrderServices orderServices;

	    @PostMapping
	    public Order createOrder(@RequestBody Order order) {
	        return orderServices.placeOrder(order);
	    }

	    @GetMapping("/{id}")
	    public Order getOrder(@PathVariable Long id) {
	        return orderServices.getById(id);
	    }

	    @GetMapping
	    public List<Order> getAllOrders() {
	        return orderServices.getAllOrders();
	    }

	    @PutMapping("/{id}")
	    public Order updateOrder(@PathVariable Long id, @RequestBody Order order) {
	        return orderServices.updateOrder(id, order);
	    }

	    @DeleteMapping("/{id}")
	    public ResponseEntity<String> cancelOrder(@PathVariable Long id) {
	        String message = orderServices.cancelOrder(id);
	        return ResponseEntity.ok(message);
	    }
}
