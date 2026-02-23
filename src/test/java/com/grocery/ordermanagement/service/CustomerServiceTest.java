package com.grocery.ordermanagement.service;

import com.grocery.ordermanagement.dto.CustomerRequest;
import com.grocery.ordermanagement.dto.CustomerResponse;
import com.grocery.ordermanagement.entity.Customer;
import com.grocery.ordermanagement.exception.DuplicateResourceException;
import com.grocery.ordermanagement.exception.ResourceNotFoundException;
import com.grocery.ordermanagement.mapper.CustomerMapper;
import com.grocery.ordermanagement.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerService Unit Tests")
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    private CustomerRequest request;
    private Customer customer;
    private CustomerResponse response;

    @BeforeEach
    void setUp() {
        request = CustomerRequest.builder()
                .name("Alice Smith")
                .email("alice@example.com")
                .address("123 Main St")
                .phone("9876543210")
                .build();

        customer = Customer.builder()
                .id(1L)
                .name("Alice Smith")
                .email("alice@example.com")
                .address("123 Main St")
                .phone("9876543210")
                .build();

        response = CustomerResponse.builder()
                .id(1L)
                .name("Alice Smith")
                .email("alice@example.com")
                .address("123 Main St")
                .phone("9876543210")
                .build();
    }

    // ------------------------------------------------------------------ //
    // CREATE
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("createCustomer - success")
    void createCustomer_success() {
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerMapper.toEntity(request)).thenReturn(customer);
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toResponse(customer)).thenReturn(response);

        CustomerResponse result = customerService.createCustomer(request);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("alice@example.com");
        verify(customerRepository).save(customer);
    }

    @Test
    @DisplayName("createCustomer - throws DuplicateResourceException for duplicate email")
    void createCustomer_duplicateEmail_throwsDuplicateResourceException() {
        when(customerRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("alice@example.com");

        verify(customerRepository, never()).save(any());
    }

    // ------------------------------------------------------------------ //
    // READ
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("getAllCustomers - returns list of CustomerResponse")
    void getAllCustomers_returnsList() {
        when(customerRepository.findAll()).thenReturn(List.of(customer));
        when(customerMapper.toResponse(customer)).thenReturn(response);

        List<CustomerResponse> result = customerService.getAllCustomers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Alice Smith");
    }

    @Test
    @DisplayName("getCustomerById - success")
    void getCustomerById_success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerMapper.toResponse(customer)).thenReturn(response);

        CustomerResponse result = customerService.getCustomerById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getCustomerById - throws ResourceNotFoundException for unknown id")
    void getCustomerById_notFound_throwsResourceNotFoundException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ------------------------------------------------------------------ //
    // UPDATE
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("updateCustomer - success")
    void updateCustomer_success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toResponse(customer)).thenReturn(response);

        CustomerResponse result = customerService.updateCustomer(1L, request);

        assertThat(result).isNotNull();
        verify(customerMapper).updateEntityFromRequest(request, customer);
    }

    @Test
    @DisplayName("updateCustomer - throws DuplicateResourceException when new email belongs to another customer")
    void updateCustomer_newEmailTaken_throwsDuplicateResourceException() {
        CustomerRequest updateReq = CustomerRequest.builder()
                .name("Alice")
                .email("bob@example.com") // different from current
                .address("Addr")
                .phone("9999999999")
                .build();

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmail("bob@example.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.updateCustomer(1L, updateReq))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("bob@example.com");
    }

    // ------------------------------------------------------------------ //
    // DELETE
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("deleteCustomer - success")
    void deleteCustomer_success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.deleteCustomer(1L);

        verify(customerRepository).delete(customer);
    }

    @Test
    @DisplayName("deleteCustomer - throws ResourceNotFoundException for unknown id")
    void deleteCustomer_notFound_throwsResourceNotFoundException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.deleteCustomer(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
