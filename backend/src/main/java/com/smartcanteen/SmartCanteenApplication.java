package com.smartcanteen;

import com.smartcanteen.entity.*;
import com.smartcanteen.repository.FoodCategoryRepository;
import com.smartcanteen.repository.FoodItemRepository;
import com.smartcanteen.repository.UserRepository;
import com.smartcanteen.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class SmartCanteenApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartCanteenApplication.class, args);
    }

    @Bean
    public CommandLineRunner initData(
            UserRepository userRepository,
            FoodCategoryRepository categoryRepository,
            FoodItemRepository foodItemRepository,
            AuthService authService) {
        return args -> {
            // Seed Admin and Staff if not existing
            if (!userRepository.existsByEmail("admin@canteen.com")) {
                authService.createAdmin("admin@canteen.com", "admin123", "Chief Canteen Admin", "9876543210");
            }

            if (!userRepository.existsByEmail("staff@canteen.com")) {
                authService.createStaff("staff@canteen.com", "staff123", "Ramesh Kumar", "9876543211", "STF-001", "Head Chef");
            }

            // Seed Categories
            if (categoryRepository.count() == 0) {
                FoodCategory breakfast = categoryRepository.save(new FoodCategory("Breakfast", "Morning delights & healthy starts", "sun"));
                FoodCategory lunch = categoryRepository.save(new FoodCategory("Lunch", "Full hearty meals & combos", "utensils"));
                FoodCategory snacks = categoryRepository.save(new FoodCategory("Snacks", "Quick bites & crispy cravings", "cookie"));
                FoodCategory beverages = categoryRepository.save(new FoodCategory("Beverages", "Refreshing coolers & hot sips", "coffee"));
                FoodCategory combos = categoryRepository.save(new FoodCategory("Combos", "Value packed lunch & snack combos", "box"));

                // Seed Vegetarian Items
                foodItemRepository.save(new FoodItem("Veg Sandwich", "Fresh tomatoes, cucumber, mint chutney & toasted multi-grain bread", new BigDecimal("60.00"), "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?w=500&auto=format&fit=crop&q=60", breakfast, FoodType.VEG, true, 10));
                foodItemRepository.save(new FoodItem("Paneer Sandwich", "Spiced grilled cottage cheese with crisp lettuce and herb sauce", new BigDecimal("85.00"), "https://images.unsplash.com/photo-1550547660-d9450f859349?w=500&auto=format&fit=crop&q=60", breakfast, FoodType.VEG, true, 12));
                foodItemRepository.save(new FoodItem("Veg Burger", "Crispy spiced potato & corn patty with fresh lettuce and mayo", new BigDecimal("90.00"), "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&auto=format&fit=crop&q=60", snacks, FoodType.VEG, true, 15));
                foodItemRepository.save(new FoodItem("Masala Dosa", "Crispy fermented crepe served with potato masala, sambar & coconut chutney", new BigDecimal("75.00"), "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500&auto=format&fit=crop&q=60", breakfast, FoodType.VEG, true, 12));
                foodItemRepository.save(new FoodItem("Paneer Roll", "Marinated paneer cubes wrapped in layered whole-wheat paratha", new BigDecimal("110.00"), "https://images.unsplash.com/photo-1626777552726-4a6b54c97e46?w=500&auto=format&fit=crop&q=60", snacks, FoodType.VEG, true, 15));
                foodItemRepository.save(new FoodItem("Veg Biryani", "Aromatic long-grain basmati rice cooked with fresh seasonal veggies & whole spices", new BigDecimal("140.00"), "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&auto=format&fit=crop&q=60", lunch, FoodType.VEG, true, 20));
                foodItemRepository.save(new FoodItem("French Fries", "Golden crispy salted potatoes served with tangy garlic tomato ketchup", new BigDecimal("70.00"), "https://images.unsplash.com/photo-1576107232684-1279f3908594?w=500&auto=format&fit=crop&q=60", snacks, FoodType.VEG, true, 8));

                // Seed Non-Vegetarian Items
                foodItemRepository.save(new FoodItem("Chicken Sandwich", "Succulent shredded chicken with pepper mayo in toasted bread", new BigDecimal("95.00"), "https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=500&auto=format&fit=crop&q=60", breakfast, FoodType.NON_VEG, true, 12));
                foodItemRepository.save(new FoodItem("Chicken Burger", "Crisp fried chicken breast fillet with caramelized onions & secret canteen sauce", new BigDecimal("130.00"), "https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=500&auto=format&fit=crop&q=60", snacks, FoodType.NON_VEG, true, 15));
                foodItemRepository.save(new FoodItem("Egg Roll", "Double beaten eggs cooked over flaky paratha with crunchy onion relish", new BigDecimal("80.00"), "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500&auto=format&fit=crop&q=60", snacks, FoodType.NON_VEG, true, 10));
                foodItemRepository.save(new FoodItem("Chicken Biryani", "Traditional Dum Biryani with tender marinated chicken pieces, raita & salan", new BigDecimal("180.00"), "https://images.unsplash.com/photo-1633945274405-b6c8069047b0?w=500&auto=format&fit=crop&q=60", lunch, FoodType.NON_VEG, true, 20));
                foodItemRepository.save(new FoodItem("Chicken Wrap", "Juicy roasted tandoori chicken tikka strips wrapped with pickled onions", new BigDecimal("140.00"), "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?w=500&auto=format&fit=crop&q=60", snacks, FoodType.NON_VEG, true, 15));
                foodItemRepository.save(new FoodItem("Egg Dosa", "Crispy South Indian dosa topped with spiced scrambled eggs and pepper", new BigDecimal("85.00"), "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500&auto=format&fit=crop&q=60", breakfast, FoodType.NON_VEG, true, 12));

                // Seed Beverages & Combos
                foodItemRepository.save(new FoodItem("Cold Coffee", "Chilled whipped coffee with rich vanilla ice cream topping", new BigDecimal("60.00"), "https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=500&auto=format&fit=crop&q=60", beverages, FoodType.VEG, true, 5));
                foodItemRepository.save(new FoodItem("Lemon Iced Tea", "Freshly brewed iced black tea infused with mint and zesty lime", new BigDecimal("50.00"), "https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=500&auto=format&fit=crop&q=60", beverages, FoodType.VEG, true, 5));
                foodItemRepository.save(new FoodItem("Deluxe Veg Combo", "Veg Biryani + French Fries + Cold Drink can", new BigDecimal("220.00"), "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&auto=format&fit=crop&q=60", combos, FoodType.VEG, true, 15));
                foodItemRepository.save(new FoodItem("Chicken Feast Combo", "Chicken Biryani + Chicken Burger + Lemon Iced Tea", new BigDecimal("320.00"), "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=500&auto=format&fit=crop&q=60", combos, FoodType.NON_VEG, true, 20));
            }
        };
    }
}
