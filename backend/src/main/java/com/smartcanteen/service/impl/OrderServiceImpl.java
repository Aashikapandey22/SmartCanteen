package com.smartcanteen.service.impl;

import com.smartcanteen.dto.request.PlaceOrderRequest;
import com.smartcanteen.dto.response.DashboardStatsResponse;
import com.smartcanteen.dto.response.OrderResponse;
import com.smartcanteen.entity.*;
import com.smartcanteen.exception.BadRequestException;
import com.smartcanteen.exception.ResourceNotFoundException;
import com.smartcanteen.repository.*;
import com.smartcanteen.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodCategoryRepository categoryRepository;

    @Override
    @Transactional
    public OrderResponse placeOrder(Long studentId, PlaceOrderRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        Cart cart = cartRepository.findByStudent_Id(studentId)
                .orElseThrow(() -> new BadRequestException("No cart found for student"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cannot place order with an empty cart");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : cart.getItems()) {
            if (!Boolean.TRUE.equals(ci.getFoodItem().getIsAvailable())) {
                throw new BadRequestException("Item " + ci.getFoodItem().getName() + " is currently unavailable. Please remove it from your cart.");
            }
            subtotal = subtotal.add(ci.getSubtotal());
        }

        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.05));
        BigDecimal grandTotal = subtotal.add(tax);

        String orderNumber = "ORD-" + System.currentTimeMillis() % 1000000;

        Order order = new Order(
                orderNumber,
                student,
                grandTotal,
                request.getPickupTime() != null ? request.getPickupTime() : "Immediate (15-20 mins)",
                request.getSpecialInstructions()
        );

        for (CartItem ci : cart.getItems()) {
            OrderItem orderItem = new OrderItem(order, ci.getFoodItem(), ci.getQuantity());
            order.addItem(orderItem);
        }

        Order saved = orderRepository.save(order);

        // Clear cart after placing order
        cart.clear();
        cartRepository.save(cart);

        return mapToOrderResponse(saved);
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        return mapToOrderResponse(order);
    }

    @Override
    public OrderResponse getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with order number: " + orderNumber));
        return mapToOrderResponse(order);
    }

    @Override
    public List<OrderResponse> getStudentOrders(Long studentId) {
        return orderRepository.findByStudent_IdOrderByOrderDateDesc(studentId).stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc().stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByOrderStatusOrderByOrderDateDesc(status).stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        order.setOrderStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        return mapToOrderResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long studentId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        if (studentId != null && !order.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("You can only cancel your own orders");
        }

        if (order.getOrderStatus() == OrderStatus.COMPLETED || order.getOrderStatus() == OrderStatus.READY_FOR_PICKUP) {
            throw new BadRequestException("Order cannot be cancelled in status: " + order.getOrderStatus());
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        return mapToOrderResponse(orderRepository.save(order));
    }

    @Override
    public DashboardStatsResponse getDashboardStats() {
        DashboardStatsResponse stats = new DashboardStatsResponse();
        stats.setTotalStudents(userRepository.countByRole(Role.STUDENT));
        stats.setTotalStaff(userRepository.countByRole(Role.STAFF));
        stats.setTotalOrders(orderRepository.count());
        stats.setPendingOrders(orderRepository.countByOrderStatus(OrderStatus.PENDING));
        stats.setPreparingOrders(orderRepository.countByOrderStatus(OrderStatus.PREPARING));
        stats.setReadyOrders(orderRepository.countByOrderStatus(OrderStatus.READY_FOR_PICKUP));
        stats.setCompletedOrders(orderRepository.countByOrderStatus(OrderStatus.COMPLETED));
        stats.setCancelledOrders(orderRepository.countByOrderStatus(OrderStatus.CANCELLED));

        BigDecimal revenue = orderRepository.calculateTotalRevenue();
        stats.setTotalRevenue(revenue != null ? revenue : BigDecimal.ZERO);

        Map<String, Long> catCount = new HashMap<>();
        for (FoodCategory c : categoryRepository.findAll()) {
            catCount.put(c.getName(), 0L);
        }
        stats.setCategoryCount(catCount);

        return stats;
    }

    private OrderResponse mapToOrderResponse(Order order) {
        OrderResponse res = new OrderResponse();
        res.setId(order.getId());
        res.setOrderNumber(order.getOrderNumber());
        if (order.getStudent() != null) {
            res.setStudentId(order.getStudent().getId());
            res.setStudentName(order.getStudent().getFullName());
            res.setStudentEmail(order.getStudent().getEmail());
        }
        res.setTotalAmount(order.getTotalAmount());
        res.setPickupTime(order.getPickupTime());
        res.setOrderDate(order.getOrderDate());
        res.setOrderStatus(order.getOrderStatus());
        res.setSpecialInstructions(order.getSpecialInstructions());

        for (OrderItem oi : order.getItems()) {
            OrderResponse.OrderItemDto dto = new OrderResponse.OrderItemDto();
            dto.setId(oi.getId());
            if (oi.getFoodItem() != null) {
                dto.setFoodItemId(oi.getFoodItem().getId());
            }
            dto.setFoodName(oi.getFoodName());
            dto.setUnitPrice(oi.getUnitPrice());
            dto.setQuantity(oi.getQuantity());
            dto.setSubtotal(oi.getSubtotal());
            res.getItems().add(dto);
        }

        return res;
    }
}
