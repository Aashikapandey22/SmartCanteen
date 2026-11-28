package com.smartcanteen.service;

import com.smartcanteen.dto.request.CartItemRequest;
import com.smartcanteen.dto.response.CartResponse;

public interface CartService {
    CartResponse getCartForStudent(Long studentId);
    CartResponse addItemToCart(Long studentId, CartItemRequest request);
    CartResponse updateItemQuantity(Long studentId, Long foodItemId, int quantity);
    CartResponse removeItemFromCart(Long studentId, Long foodItemId);
    void clearCart(Long studentId);
}
