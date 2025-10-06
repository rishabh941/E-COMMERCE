package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.example.demo.dto.Customer;
import com.example.demo.dto.Product;
import com.example.demo.InsufficientStockException;
import com.example.demo.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

public class OrderServiceExceptionTests {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServices orderServices;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testResourceNotFoundException() {
        Order order = new Order();
        order.setProductId(1L);
        order.setCustomerId(1L);

        // Mock Product Service call — return 404 (simulate product not found)
        when(restTemplate.getForObject("http://ProductServices/products/" + order.getProductId(), Product.class))
                .thenThrow(HttpClientErrorException.NotFound.class);

        assertThrows(ResourceNotFoundException.class, () -> {
            orderServices.placeOrder(order);
        });
    }

    @Test
    void testInsufficientStockException() {
        Order order = new Order();
        order.setProductId(1L);
        order.setCustomerId(1L);
        order.setQuantity(10);

        // Mock Product and Customer responses
        Product product = new Product();
        product.setId(1L);
        product.setName("MacBook");
        product.setQuantity(5); // less than order quantity
        product.setPrice(1000.0);

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Rishabh");

        when(restTemplate.getForObject("http://ProductServices/products/" + order.getProductId(), Product.class))
                .thenReturn(product);
        when(restTemplate.getForObject("http://CustomerServices/customers/" + order.getCustomerId(), Customer.class))
                .thenReturn(customer);

        assertThrows(InsufficientStockException.class, () -> {
            orderServices.placeOrder(order);
        });
    }
}
