package com.smartcanteen.service.impl;

import com.smartcanteen.dto.request.CartItemRequest;
import com.smartcanteen.dto.response.CartResponse;
import com.smartcanteen.entity.Cart;
import com.smartcanteen.entity.CartItem;
import com.smartcanteen.entity.FoodItem;
import com.smartcanteen.entity.Student;
import com.smartcanteen.exception.BadRequestException;
import com.smartcanteen.exception.ResourceNotFoundException;
import com.smartcanteen.repository.CartItemRepository;
import com.smartcanteen.repository.CartRepository;
import com.smartcanteen.repository.FoodItemRepository;
import com.smartcanteen.repository.StudentRepository;
import com.smartcanteen.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private FoodItemRepository foodItemRepository;

    @Autowired
    private StudentRepository studentRepository;

    private Cart getOrCreateCart(Long studentId) {
        return cartRepository.findByStudent_Id(studentId)
                .orElseGet(() -> {
                    Student student = studentRepository.findById(studentId)
                            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));
                    Cart newCart = new Cart(student);
                    return cartRepository.save(newCart);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCartForStudent(Long studentId) {
        Cart cart = getOrCreateCart(studentId);
        return mapToCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItemToCart(Long studentId, CartItemRequest request) {
        Cart cart = getOrCreateCart(studentId);
        FoodItem foodItem = foodItemRepository.findById(request.getFoodItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found with ID: " + request.getFoodItemId()));

        if (!Boolean.TRUE.equals(foodItem.getIsAvailable())) {
            throw new BadRequestException("Item " + foodItem.getName() + " is currently out of stock");
        }

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getFoodItem().getId().equals(foodItem.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
        } else {
            CartItem newItem = new CartItem(cart, foodItem, request.getQuantity());
            cart.addItem(newItem);
        }

        Cart saved = cartRepository.save(cart);
        return mapToCartResponse(saved);
    }

    @Override
    @Transactional
    public CartResponse updateItemQuantity(Long studentId, Long foodItemId, int quantity) {
        Cart cart = getOrCreateCart(studentId);

        if (quantity <= 0) {
            return removeItemFromCart(studentId, foodItemId);
        }

        cart.getItems().stream()
                .filter(item -> item.getFoodItem().getId().equals(foodItemId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(quantity));

        Cart saved = cartRepository.save(cart);
        return mapToCartResponse(saved);
    }

    @Override
    @Transactional
    public CartResponse removeItemFromCart(Long studentId, Long foodItemId) {
        Cart cart = getOrCreateCart(studentId);
        cart.getItems().removeIf(item -> item.getFoodItem().getId().equals(foodItemId));
        Cart saved = cartRepository.save(cart);
        return mapToCartResponse(saved);
    }

    @Override
    @Transactional
    public void clearCart(Long studentId) {
        Cart cart = getOrCreateCart(studentId);
        cart.clear();
        cartRepository.save(cart);
    }

    private CartResponse mapToCartResponse(Cart cart) {
        CartResponse response = new CartResponse();
        response.setId(cart.getId());
        if (cart.getStudent() != null) {
            response.setStudentId(cart.getStudent().getId());
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        int totalQty = 0;

        for (CartItem item : cart.getItems()) {
            CartResponse.CartItemDto dto = new CartResponse.CartItemDto();
            dto.setId(item.getId());
            dto.setFoodItemId(item.getFoodItem().getId());
            dto.setFoodName(item.getFoodItem().getName());
            dto.setPrice(item.getFoodItem().getPrice());
            dto.setImageUrl(item.getFoodItem().getImageUrl());
            dto.setFoodType(item.getFoodItem().getFoodType().name());
            dto.setQuantity(item.getQuantity());
            dto.setSubtotal(item.getSubtotal());

            subtotal = subtotal.add(item.getSubtotal());
            totalQty += item.getQuantity();
            response.getItems().add(dto);
        }

        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.05)); // 5% GST
        BigDecimal total = subtotal.add(tax);

        response.setSubtotal(subtotal);
        response.setTax(tax);
        response.setTotal(total);
        response.setTotalQuantity(totalQty);

        return response;
    }
}
