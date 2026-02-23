package com.grocery.ordermanagement.controller;

import com.grocery.ordermanagement.dto.GroceryItemRequest;
import com.grocery.ordermanagement.dto.GroceryItemResponse;
import com.grocery.ordermanagement.service.GroceryItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/grocery-items")
@RequiredArgsConstructor
public class GroceryItemController {

    private final GroceryItemService groceryItemService;

    /**
     * POST /api/v1/grocery-items
     * Create a new grocery item.
     */
    @PostMapping
    public ResponseEntity<GroceryItemResponse> createGroceryItem(@Valid @RequestBody GroceryItemRequest request) {
        GroceryItemResponse response = groceryItemService.createGroceryItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/v1/grocery-items
     * Retrieve all grocery items or filter by category (?category=Dairy).
     */
    @GetMapping
    public ResponseEntity<List<GroceryItemResponse>> getGroceryItems(
            @RequestParam(required = false) String category) {
        if (category != null && !category.isBlank()) {
            return ResponseEntity.ok(groceryItemService.getGroceryItemsByCategory(category));
        }
        return ResponseEntity.ok(groceryItemService.getAllGroceryItems());
    }

    /**
     * GET /api/v1/grocery-items/{id}
     * Retrieve a single grocery item by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<GroceryItemResponse> getGroceryItemById(@PathVariable Long id) {
        return ResponseEntity.ok(groceryItemService.getGroceryItemById(id));
    }

    /**
     * PUT /api/v1/grocery-items/{id}
     * Update an existing grocery item.
     */
    @PutMapping("/{id}")
    public ResponseEntity<GroceryItemResponse> updateGroceryItem(
            @PathVariable Long id,
            @Valid @RequestBody GroceryItemRequest request) {
        return ResponseEntity.ok(groceryItemService.updateGroceryItem(id, request));
    }

    /**
     * DELETE /api/v1/grocery-items/{id}
     * Delete a grocery item by ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroceryItem(@PathVariable Long id) {
        groceryItemService.deleteGroceryItem(id);
        return ResponseEntity.noContent().build();
    }
}
