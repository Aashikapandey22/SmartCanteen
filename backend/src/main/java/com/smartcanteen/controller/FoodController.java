package com.smartcanteen.controller;

import com.smartcanteen.dto.request.FoodItemRequest;
import com.smartcanteen.dto.response.ApiResponse;
import com.smartcanteen.dto.response.FoodItemResponse;
import com.smartcanteen.entity.FoodCategory;
import com.smartcanteen.entity.FoodType;
import com.smartcanteen.service.FoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
@Tag(name = "Food Management", description = "Food Items, Veg/Non-Veg Filtering, Categories, Availability")
public class FoodController {

    @Autowired
    private FoodService foodService;

    @GetMapping
    @Operation(summary = "Get all foods with optional filters (foodType: VEG/NON_VEG, category, search)")
    public ResponseEntity<ApiResponse<List<FoodItemResponse>>> getFoods(
            @RequestParam(required = false) FoodType foodType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        
        List<FoodItemResponse> foods;
        if (foodType != null || (category != null && !category.isEmpty()) || (search != null && !search.isEmpty())) {
            foods = foodService.filterFoods(foodType, category, search);
        } else {
            foods = foodService.getAllFoods();
        }
        return ResponseEntity.ok(ApiResponse.success("Foods retrieved successfully", foods));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get food item details by ID")
    public ResponseEntity<ApiResponse<FoodItemResponse>> getFoodById(@PathVariable Long id) {
        FoodItemResponse food = foodService.getFoodById(id);
        return ResponseEntity.ok(ApiResponse.success("Food retrieved", food));
    }

    @GetMapping("/search")
    @Operation(summary = "Search food items by name")
    public ResponseEntity<ApiResponse<List<FoodItemResponse>>> searchFoods(@RequestParam String name) {
        List<FoodItemResponse> foods = foodService.filterFoods(null, null, name);
        return ResponseEntity.ok(ApiResponse.success("Search results", foods));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add a new food item (Admin only)")
    public ResponseEntity<ApiResponse<FoodItemResponse>> addFood(@Valid @RequestBody FoodItemRequest request) {
        FoodItemResponse created = foodService.addFood(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Food item added successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update food item (Admin only)")
    public ResponseEntity<ApiResponse<FoodItemResponse>> updateFood(@PathVariable Long id, @Valid @RequestBody FoodItemRequest request) {
        FoodItemResponse updated = foodService.updateFood(id, request);
        return ResponseEntity.ok(ApiResponse.success("Food item updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete food item (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteFood(@PathVariable Long id) {
        foodService.deleteFood(id);
        return ResponseEntity.ok(ApiResponse.success("Food item deleted successfully", null));
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @Operation(summary = "Update food item availability (Staff & Admin)")
    public ResponseEntity<ApiResponse<FoodItemResponse>> updateAvailability(
            @PathVariable Long id,
            @RequestParam boolean isAvailable) {
        FoodItemResponse updated = foodService.updateAvailability(id, isAvailable);
        return ResponseEntity.ok(ApiResponse.success("Food availability updated", updated));
    }
}
