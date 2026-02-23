package com.grocery.ordermanagement.service;

import com.grocery.ordermanagement.dto.GroceryItemRequest;
import com.grocery.ordermanagement.dto.GroceryItemResponse;
import com.grocery.ordermanagement.entity.GroceryItem;
import com.grocery.ordermanagement.exception.DuplicateResourceException;
import com.grocery.ordermanagement.exception.ResourceNotFoundException;
import com.grocery.ordermanagement.mapper.GroceryItemMapper;
import com.grocery.ordermanagement.repository.GroceryItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GroceryItemService Unit Tests")
class GroceryItemServiceTest {

    @Mock
    private GroceryItemRepository groceryItemRepository;

    @Mock
    private GroceryItemMapper groceryItemMapper;

    @InjectMocks
    private GroceryItemService groceryItemService;

    private GroceryItemRequest request;
    private GroceryItem item;
    private GroceryItemResponse response;

    @BeforeEach
    void setUp() {
        request = GroceryItemRequest.builder()
                .name("Whole Milk")
                .category("Dairy")
                .price(new BigDecimal("2.99"))
                .quantity(100)
                .build();

        item = GroceryItem.builder()
                .id(1L)
                .name("Whole Milk")
                .category("Dairy")
                .price(new BigDecimal("2.99"))
                .quantity(100)
                .build();

        response = GroceryItemResponse.builder()
                .id(1L)
                .name("Whole Milk")
                .category("Dairy")
                .price(new BigDecimal("2.99"))
                .quantity(100)
                .build();
    }

    // ------------------------------------------------------------------ //
    // CREATE
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("createGroceryItem - success")
    void createGroceryItem_success() {
        when(groceryItemRepository.existsByNameAndCategory("Whole Milk", "Dairy")).thenReturn(false);
        when(groceryItemMapper.toEntity(request)).thenReturn(item);
        when(groceryItemRepository.save(item)).thenReturn(item);
        when(groceryItemMapper.toResponse(item)).thenReturn(response);

        GroceryItemResponse result = groceryItemService.createGroceryItem(request);

        assertThat(result).isNotNull();
        assertThat(result.getPrice()).isEqualByComparingTo("2.99");
        verify(groceryItemRepository).save(item);
    }

    @Test
    @DisplayName("createGroceryItem - throws DuplicateResourceException for duplicate name+category")
    void createGroceryItem_duplicate_throws() {
        when(groceryItemRepository.existsByNameAndCategory("Whole Milk", "Dairy")).thenReturn(true);

        assertThatThrownBy(() -> groceryItemService.createGroceryItem(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Whole Milk");

        verify(groceryItemRepository, never()).save(any());
    }

    // ------------------------------------------------------------------ //
    // READ
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("getAllGroceryItems - returns list")
    void getAllGroceryItems_returnsList() {
        when(groceryItemRepository.findAll()).thenReturn(List.of(item));
        when(groceryItemMapper.toResponse(item)).thenReturn(response);

        List<GroceryItemResponse> result = groceryItemService.getAllGroceryItems();

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getGroceryItemById - success")
    void getGroceryItemById_success() {
        when(groceryItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(groceryItemMapper.toResponse(item)).thenReturn(response);

        GroceryItemResponse result = groceryItemService.getGroceryItemById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getGroceryItemById - throws ResourceNotFoundException")
    void getGroceryItemById_notFound_throws() {
        when(groceryItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groceryItemService.getGroceryItemById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("getGroceryItemsByCategory - returns filtered list")
    void getGroceryItemsByCategory_returnsFiltered() {
        when(groceryItemRepository.findByCategory("Dairy")).thenReturn(List.of(item));
        when(groceryItemMapper.toResponse(item)).thenReturn(response);

        List<GroceryItemResponse> result = groceryItemService.getGroceryItemsByCategory("Dairy");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isEqualTo("Dairy");
    }

    // ------------------------------------------------------------------ //
    // UPDATE
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("updateGroceryItem - success with same name/category")
    void updateGroceryItem_sameNameCategory_success() {
        when(groceryItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(groceryItemRepository.save(item)).thenReturn(item);
        when(groceryItemMapper.toResponse(item)).thenReturn(response);

        GroceryItemResponse result = groceryItemService.updateGroceryItem(1L, request);

        assertThat(result).isNotNull();
        verify(groceryItemMapper).updateEntityFromRequest(request, item);
    }

    // ------------------------------------------------------------------ //
    // DELETE
    // ------------------------------------------------------------------ //

    @Test
    @DisplayName("deleteGroceryItem - success")
    void deleteGroceryItem_success() {
        when(groceryItemRepository.findById(1L)).thenReturn(Optional.of(item));

        groceryItemService.deleteGroceryItem(1L);

        verify(groceryItemRepository).delete(item);
    }

    @Test
    @DisplayName("deleteGroceryItem - throws ResourceNotFoundException for unknown id")
    void deleteGroceryItem_notFound_throws() {
        when(groceryItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groceryItemService.deleteGroceryItem(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
