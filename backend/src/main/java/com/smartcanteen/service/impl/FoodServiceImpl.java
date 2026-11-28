package com.smartcanteen.service.impl;

import com.smartcanteen.dto.request.FoodItemRequest;
import com.smartcanteen.dto.response.FoodItemResponse;
import com.smartcanteen.entity.FoodCategory;
import com.smartcanteen.entity.FoodItem;
import com.smartcanteen.entity.FoodType;
import com.smartcanteen.exception.ResourceNotFoundException;
import com.smartcanteen.repository.FoodCategoryRepository;
import com.smartcanteen.repository.FoodItemRepository;
import com.smartcanteen.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FoodServiceImpl implements FoodService {

    @Autowired
    private FoodItemRepository foodItemRepository;

    @Autowired
    private FoodCategoryRepository categoryRepository;

    @Override
    @Transactional
    public FoodItemResponse addFood(FoodItemRequest request) {
        FoodCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        FoodItem item = new FoodItem(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getImageUrl(),
                category,
                request.getFoodType(),
                request.getIsAvailable(),
                request.getPreparationTimeMinutes()
        );

        FoodItem saved = foodItemRepository.save(item);
        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public FoodItemResponse updateFood(Long id, FoodItemRequest request) {
        FoodItem item = foodItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found with ID: " + id));

        FoodCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImageUrl(request.getImageUrl());
        item.setCategory(category);
        item.setFoodType(request.getFoodType());
        item.setIsAvailable(request.getIsAvailable());
        item.setPreparationTimeMinutes(request.getPreparationTimeMinutes());

        FoodItem updated = foodItemRepository.save(item);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteFood(Long id) {
        if (!foodItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Food item not found with ID: " + id);
        }
        foodItemRepository.deleteById(id);
    }

    @Override
    public FoodItemResponse getFoodById(Long id) {
        FoodItem item = foodItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found with ID: " + id));
        return mapToResponse(item);
    }

    @Override
    public List<FoodItemResponse> getAllFoods() {
        return foodItemRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<FoodItemResponse> getFoodsByType(FoodType foodType) {
        return foodItemRepository.findByFoodType(foodType).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<FoodItemResponse> filterFoods(FoodType foodType, String category, String search) {
        String cleanCategory = (category != null && !category.isBlank() && !category.equalsIgnoreCase("ALL")) ? category.trim() : null;
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;

        return foodItemRepository.filterFoods(foodType, cleanCategory, cleanSearch).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FoodItemResponse updateAvailability(Long id, boolean isAvailable) {
        FoodItem item = foodItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found with ID: " + id));
        item.setIsAvailable(isAvailable);
        return mapToResponse(foodItemRepository.save(item));
    }

    @Override
    public List<FoodCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    @Transactional
    public FoodCategory addCategory(String name, String description, String iconName) {
        FoodCategory category = new FoodCategory(name, description, iconName);
        return categoryRepository.save(category);
    }

    private FoodItemResponse mapToResponse(FoodItem item) {
        FoodItemResponse response = new FoodItemResponse();
        response.setId(item.getId());
        response.setName(item.getName());
        response.setDescription(item.getDescription());
        response.setPrice(item.getPrice());
        response.setImageUrl(item.getImageUrl());
        if (item.getCategory() != null) {
            response.setCategoryId(item.getCategory().getId());
            response.setCategoryName(item.getCategory().getName());
        }
        response.setFoodType(item.getFoodType());
        response.setIsAvailable(item.getIsAvailable());
        response.setPreparationTimeMinutes(item.getPreparationTimeMinutes());
        return response;
    }
}
