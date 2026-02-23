package com.grocery.ordermanagement.service;

import com.grocery.ordermanagement.dto.OrderRequest;
import com.grocery.ordermanagement.dto.OrderResponse;
import com.grocery.ordermanagement.entity.Customer;
import com.grocery.ordermanagement.entity.GroceryItem;
import com.grocery.ordermanagement.entity.Order;
import com.grocery.ordermanagement.exception.ResourceNotFoundException;
import com.grocery.ordermanagement.mapper.OrderMapper;
import com.grocery.ordermanagement.repository.CustomerRepository;
import com.grocery.ordermanagement.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final GroceryItemService groceryItemService;
    private final OrderMapper orderMapper;

    // ------------------------------------------------------------------ //
    //  CREATE
    // ------------------------------------------------------------------ //
    public OrderResponse createOrder(OrderRequest request) {
        Customer customer = findCustomerOrThrow(request.getCustomerId());
        List<GroceryItem> items = resolveItems(request.getGroceryItemIds());

        Order order = Order.builder()
                .customer(customer)
                .groceryItems(items)
                .totalPrice(calculateTotal(items))
                .build();

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------ //
    //  READ ALL
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ //
    //  READ ONE
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = findOrderOrThrow(id);
        return orderMapper.toResponse(order);
    }

    // ------------------------------------------------------------------ //
    //  READ BY CUSTOMER
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomer(Long customerId) {
        // Validate customer exists first
        findCustomerOrThrow(customerId);
        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ //
    //  UPDATE
    // ------------------------------------------------------------------ //
    public OrderResponse updateOrder(Long id, OrderRequest request) {
        Order order = findOrderOrThrow(id);
        Customer customer = findCustomerOrThrow(request.getCustomerId());
        List<GroceryItem> items = resolveItems(request.getGroceryItemIds());

        order.setCustomer(customer);
        order.setGroceryItems(items);
        order.setTotalPrice(calculateTotal(items));

        Order updated = orderRepository.save(order);
        return orderMapper.toResponse(updated);
    }

    // ------------------------------------------------------------------ //
    //  DELETE
    // ------------------------------------------------------------------ //
    public void deleteOrder(Long id) {
        Order order = findOrderOrThrow(id);
        orderRepository.delete(order);
    }

    // ------------------------------------------------------------------ //
    //  Helpers
    // ------------------------------------------------------------------ //
    private Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
    }

    private Customer findCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }

    private List<GroceryItem> resolveItems(List<Long> itemIds) {
        return itemIds.stream()
                .map(groceryItemService::findItemOrThrow)
                .collect(Collectors.toList());
    }

    private BigDecimal calculateTotal(List<GroceryItem> items) {
        return items.stream()
                .map(GroceryItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
