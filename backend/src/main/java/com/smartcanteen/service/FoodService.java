package com.smartcanteen.service;

import com.smartcanteen.dto.request.FoodItemRequest;
import com.smartcanteen.dto.response.FoodItemResponse;
import com.smartcanteen.entity.FoodCategory;
import com.smartcanteen.entity.FoodType;

import java.util.List;

public interface FoodService {
    FoodItemResponse addFood(FoodItemRequest request);
    FoodItemResponse updateFood(Long id, FoodItemRequest request);
    void deleteFood(Long id);
    FoodItemResponse getFoodById(Long id);
    List<FoodItemResponse> getAllFoods();
    List<FoodItemResponse> getFoodsByType(FoodType foodType);
    List<FoodItemResponse> filterFoods(FoodType foodType, String category, String search);
    FoodItemResponse updateAvailability(Long id, boolean isAvailable);
    List<FoodCategory> getAllCategories();
    FoodCategory addCategory(String name, String description, String iconName);
}
