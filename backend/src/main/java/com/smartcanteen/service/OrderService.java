package com.smartcanteen.service;

import com.smartcanteen.dto.request.PlaceOrderRequest;
import com.smartcanteen.dto.response.DashboardStatsResponse;
import com.smartcanteen.dto.response.OrderResponse;
import com.smartcanteen.entity.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(Long studentId, PlaceOrderRequest request);
    OrderResponse getOrderById(Long orderId);
    OrderResponse getOrderByOrderNumber(String orderNumber);
    List<OrderResponse> getStudentOrders(Long studentId);
    List<OrderResponse> getAllOrders();
    List<OrderResponse> getOrdersByStatus(OrderStatus status);
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
    OrderResponse cancelOrder(Long orderId, Long studentId);
    DashboardStatsResponse getDashboardStats();
}
