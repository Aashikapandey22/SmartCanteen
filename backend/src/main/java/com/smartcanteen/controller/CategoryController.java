package com.smartcanteen.controller;

import com.smartcanteen.dto.response.ApiResponse;
import com.smartcanteen.entity.FoodCategory;
import com.smartcanteen.service.FoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Food Categories", description = "Category Management")
public class CategoryController {

    @Autowired
    private FoodService foodService;

    @GetMapping
    @Operation(summary = "Get all categories")
    public ResponseEntity<ApiResponse<List<FoodCategory>>> getCategories() {
        return ResponseEntity.ok(ApiResponse.success("Categories retrieved", foodService.getAllCategories()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add a new category (Admin only)")
    public ResponseEntity<ApiResponse<FoodCategory>> addCategory(@RequestBody Map<String, String> body) {
        FoodCategory cat = foodService.addCategory(
                body.get("name"),
                body.get("description"),
                body.get("iconName")
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Category created", cat));
    }
}
