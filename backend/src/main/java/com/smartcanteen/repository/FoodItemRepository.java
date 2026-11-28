package com.smartcanteen.repository;

import com.smartcanteen.entity.FoodCategory;
import com.smartcanteen.entity.FoodItem;
import com.smartcanteen.entity.FoodType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    List<FoodItem> findByFoodType(FoodType foodType);
    List<FoodItem> findByCategory(FoodCategory category);
    List<FoodItem> findByCategory_NameIgnoreCase(String categoryName);
    List<FoodItem> findByCategory_NameIgnoreCaseAndFoodType(String categoryName, FoodType foodType);
    List<FoodItem> findByNameContainingIgnoreCase(String name);
    List<FoodItem> findByIsAvailableTrue();
    
    @Query("SELECT f FROM FoodItem f WHERE " +
           "(:foodType IS NULL OR f.foodType = :foodType) AND " +
           "(:categoryName IS NULL OR LOWER(f.category.name) = LOWER(:categoryName)) AND " +
           "(:searchTerm IS NULL OR LOWER(f.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(f.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<FoodItem> filterFoods(@Param("foodType") FoodType foodType,
                               @Param("categoryName") String categoryName,
                               @Param("searchTerm") String searchTerm);
}
