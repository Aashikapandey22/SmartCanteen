package com.smartcanteen.controller;

import com.smartcanteen.dto.response.ApiResponse;
import com.smartcanteen.dto.response.DashboardStatsResponse;
import com.smartcanteen.dto.response.OrderResponse;
import com.smartcanteen.entity.OrderStatus;
import com.smartcanteen.service.FoodService;
import com.smartcanteen.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
@Tag(name = "Staff Management", description = "Canteen Staff Dashboard & Order Workflows")
public class StaffController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private FoodService foodService;

    @GetMapping("/orders/incoming")
    @Operation(summary = "View incoming & pending orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getIncomingOrders() {
        return ResponseEntity.ok(ApiResponse.success("Incoming orders", orderService.getOrdersByStatus(OrderStatus.PENDING)));
    }

    @GetMapping("/orders/preparing")
    @Operation(summary = "View preparing orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getPreparingOrders() {
        return ResponseEntity.ok(ApiResponse.success("Preparing orders", orderService.getOrdersByStatus(OrderStatus.PREPARING)));
    }

    @GetMapping("/orders/completed")
    @Operation(summary = "View completed orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getCompletedOrders() {
        return ResponseEntity.ok(ApiResponse.success("Completed orders", orderService.getOrdersByStatus(OrderStatus.COMPLETED)));
    }

    @PatchMapping("/orders/{id}/status")
    @Operation(summary = "Staff update order status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", orderService.updateOrderStatus(id, status)));
    }

    @PatchMapping("/foods/{id}/availability")
    @Operation(summary = "Staff toggle food availability")
    public ResponseEntity<ApiResponse<?>> updateAvailability(
            @PathVariable Long id,
            @RequestParam boolean isAvailable) {
        return ResponseEntity.ok(ApiResponse.success("Food availability updated", foodService.updateAvailability(id, isAvailable)));
    }
}
