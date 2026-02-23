package com.grocery.ordermanagement.service;

import com.grocery.ordermanagement.dto.GroceryItemRequest;
import com.grocery.ordermanagement.dto.GroceryItemResponse;
import com.grocery.ordermanagement.entity.GroceryItem;
import com.grocery.ordermanagement.exception.DuplicateResourceException;
import com.grocery.ordermanagement.exception.ResourceNotFoundException;
import com.grocery.ordermanagement.mapper.GroceryItemMapper;
import com.grocery.ordermanagement.repository.GroceryItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GroceryItemService {

    private final GroceryItemRepository groceryItemRepository;
    private final GroceryItemMapper groceryItemMapper;

    // ------------------------------------------------------------------ //
    //  CREATE
    // ------------------------------------------------------------------ //
    public GroceryItemResponse createGroceryItem(GroceryItemRequest request) {
        if (groceryItemRepository.existsByNameAndCategory(request.getName(), request.getCategory())) {
            throw new DuplicateResourceException(
                    "Grocery item '" + request.getName() + "' already exists in category '" + request.getCategory() + "'");
        }
        GroceryItem item = groceryItemMapper.toEntity(request);
        GroceryItem saved = groceryItemRepository.save(item);
        return groceryItemMapper.toResponse(saved);
    }

    // ------------------------------------------------------------------ //
    //  READ ALL
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public List<GroceryItemResponse> getAllGroceryItems() {
        return groceryItemRepository.findAll()
                .stream()
                .map(groceryItemMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ //
    //  READ ONE
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public GroceryItemResponse getGroceryItemById(Long id) {
        GroceryItem item = findItemOrThrow(id);
        return groceryItemMapper.toResponse(item);
    }

    // ------------------------------------------------------------------ //
    //  READ BY CATEGORY
    // ------------------------------------------------------------------ //
    @Transactional(readOnly = true)
    public List<GroceryItemResponse> getGroceryItemsByCategory(String category) {
        return groceryItemRepository.findByCategory(category)
                .stream()
                .map(groceryItemMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ //
    //  UPDATE
    // ------------------------------------------------------------------ //
    public GroceryItemResponse updateGroceryItem(Long id, GroceryItemRequest request) {
        GroceryItem item = findItemOrThrow(id);

        // Duplicate check: skip if the same item is updating itself
        boolean sameName = item.getName().equalsIgnoreCase(request.getName());
        boolean sameCategory = item.getCategory().equalsIgnoreCase(request.getCategory());
        if (!(sameName && sameCategory)
                && groceryItemRepository.existsByNameAndCategory(request.getName(), request.getCategory())) {
            throw new DuplicateResourceException(
                    "Grocery item '" + request.getName() + "' already exists in category '" + request.getCategory() + "'");
        }

        groceryItemMapper.updateEntityFromRequest(request, item);
        GroceryItem updated = groceryItemRepository.save(item);
        return groceryItemMapper.toResponse(updated);
    }

    // ------------------------------------------------------------------ //
    //  DELETE
    // ------------------------------------------------------------------ //
    public void deleteGroceryItem(Long id) {
        GroceryItem item = findItemOrThrow(id);
        groceryItemRepository.delete(item);
    }

    // ------------------------------------------------------------------ //
    //  Helper
    // ------------------------------------------------------------------ //
    public GroceryItem findItemOrThrow(Long id) {
        return groceryItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GroceryItem", "id", id));
    }
}
