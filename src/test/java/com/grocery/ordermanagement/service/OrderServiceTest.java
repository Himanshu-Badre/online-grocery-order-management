package com.grocery.ordermanagement.service;

import com.grocery.ordermanagement.dto.OrderRequest;
import com.grocery.ordermanagement.dto.OrderResponse;
import com.grocery.ordermanagement.entity.Customer;
import com.grocery.ordermanagement.entity.GroceryItem;
import com.grocery.ordermanagement.entity.Order;
import com.grocery.ordermanagement.exception.ResourceNotFoundException;
import com.grocery.ordermanagement.mapper.OrderMapper;
import com.grocery.ordermanagement.repository.CustomerRepository;
import com.grocery.ordermanagement.repository.GroceryItemRepository;
import com.grocery.ordermanagement.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private GroceryItemService groceryItemService;
    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;

    private Customer customer;
    private GroceryItem item;
    private Order order;
    private OrderRequest request;
    private OrderResponse response;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("Alice Smith")
                .email("alice@example.com")
                .address("123 Main St")
                .phone("9876543210")
                .build();

        item = GroceryItem.builder()
                .id(1L)
                .name("Whole Milk")
                .category("Dairy")
                .price(new BigDecimal("2.99"))
                .quantity(100)
                .build();

        order = Order.builder()
                .id(1L)
                .customer(customer)
                .groceryItems(List.of(item))
                .orderDate(LocalDateTime.now())
                .totalPrice(new BigDecimal("2.99"))
                .build();

        request = OrderRequest.builder()
                .customerId(1L)
                .groceryItemIds(List.of(1L))
                .build();

        response = OrderResponse.builder()
                .id(1L)
                .orderDate(LocalDateTime.now())
                .totalPrice(new BigDecimal("2.99"))
                .build();
    }

    // ------------------------------------------------------------------ //
    // CREATE
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("createOrder - success")
    void createOrder_success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(groceryItemService.findItemOrThrow(1L)).thenReturn(item);
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toResponse(order)).thenReturn(response);

        OrderResponse result = orderService.createOrder(request);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    @DisplayName("createOrder - throws ResourceNotFoundException for invalid customer")
    void createOrder_invalidCustomer_throws() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        OrderRequest badReq = OrderRequest.builder().customerId(99L).groceryItemIds(List.of(1L)).build();

        assertThatThrownBy(() -> orderService.createOrder(badReq))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("createOrder - throws ResourceNotFoundException for invalid grocery item")
    void createOrder_invalidItem_throws() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(groceryItemService.findItemOrThrow(99L))
                .thenThrow(new ResourceNotFoundException("GroceryItem", "id", 99L));

        OrderRequest badReq = OrderRequest.builder().customerId(1L).groceryItemIds(List.of(99L)).build();

        assertThatThrownBy(() -> orderService.createOrder(badReq))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ------------------------------------------------------------------ //
    // READ
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("getAllOrders - returns list")
    void getAllOrders_returnsList() {
        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(orderMapper.toResponse(order)).thenReturn(response);

        List<OrderResponse> result = orderService.getAllOrders();

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getOrderById - success")
    void getOrderById_success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderMapper.toResponse(order)).thenReturn(response);

        OrderResponse result = orderService.getOrderById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getOrderById - throws ResourceNotFoundException")
    void getOrderById_notFound_throws() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getOrdersByCustomer - returns orders for valid customer")
    void getOrdersByCustomer_returnsOrders() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(orderRepository.findByCustomerId(1L)).thenReturn(List.of(order));
        when(orderMapper.toResponse(order)).thenReturn(response);

        List<OrderResponse> result = orderService.getOrdersByCustomer(1L);

        assertThat(result).hasSize(1);
    }

    // ------------------------------------------------------------------ //
    // DELETE
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("deleteOrder - success")
    void deleteOrder_success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.deleteOrder(1L);

        verify(orderRepository).delete(order);
    }

    @Test
    @DisplayName("deleteOrder - throws ResourceNotFoundException for unknown id")
    void deleteOrder_notFound_throws() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteOrder(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
