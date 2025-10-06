package com.example.demo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.example.demo.dto.Customer;
import com.example.demo.dto.Product;

@Service
public class OrderServices {

	 @Autowired
	    private RestTemplate restTemplate;

	    @Autowired
	    private OrderRepository orderRepository;

	    public Order placeOrder(Order order) {
	        try {
	            Product product = restTemplate.getForObject(
	                    "http://ProductServices/products/" + order.getProductId(),
	                    Product.class);

	            Customer customer = restTemplate.getForObject(
	                    "http://CustomerServices/customers/" + order.getCustomerId(),
	                    Customer.class);

	            if (product == null || customer == null) {
	                throw new ResourceNotFoundException("Invalid product or customer ID");
	            }

	            if (order.getQuantity() > product.getQuantity()) {
	                throw new InsufficientStockException("Insufficient stock available");
	            }

	            product.setQuantity(product.getQuantity() - order.getQuantity());
	            restTemplate.put("http://ProductServices/products/" + product.getId(), product);

	            order.setTotalPrice(order.getQuantity() * product.getPrice());
	            return orderRepository.save(order);

	        } catch (HttpClientErrorException e) {
	            throw new ResourceNotFoundException("Product or Customer not found");
	        } catch (Exception e) {
	            throw new RuntimeException("Error while placing order: " + e.getMessage());
	        }
	    }

	    public Order getById(Long id) {
	        return orderRepository.findById(id)
	                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
	    }

	    public List<Order> getAllOrders() {
	        return orderRepository.findAll();
	    }

	    public Order updateOrder(Long id, Order updatedOrder) {
	        Order existingOrder = orderRepository.findById(id)
	                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));

	        if (updatedOrder.getQuantity() > 0) {
	            existingOrder.setQuantity(updatedOrder.getQuantity());
	            existingOrder.setTotalPrice(existingOrder.getQuantity() * updatedOrder.getTotalPrice());
	        }

	        if (updatedOrder.getProductId() != null) {
	            existingOrder.setProductId(updatedOrder.getProductId());
	        }

	        return orderRepository.save(existingOrder);
	    }

	    public void deleteOrder(Long id) {
	        Order existingOrder = orderRepository.findById(id)
	                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
	        orderRepository.delete(existingOrder);
	    }

 	    public String cancelOrder(Long id) {
	        Order order = orderRepository.findById(id)
	                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));

	        Product product = restTemplate.getForObject(
	                "http://ProductServices/products/" + order.getProductId(),
	                Product.class);

	        if (product != null) {
	            product.setQuantity(product.getQuantity() + order.getQuantity());
	            restTemplate.put("http://ProductServices/products/" + product.getId(), product);
	        }

	        orderRepository.delete(order);
	        return "Order cancelled successfully and stock restored.";
	    }
}
