package com.smartcanteen.controller;

import com.smartcanteen.dto.request.LoginRequest;
import com.smartcanteen.dto.request.StudentRegisterRequest;
import com.smartcanteen.dto.response.ApiResponse;
import com.smartcanteen.dto.response.AuthResponse;
import com.smartcanteen.entity.Role;
import com.smartcanteen.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication & Registration", description = "Student Registration, Student/Staff/Admin Login")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/student/register")
    @Operation(summary = "Register new student")
    public ResponseEntity<ApiResponse<AuthResponse>> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        AuthResponse response = authService.registerStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student registered successfully", response));
    }

    @PostMapping("/student/login")
    @Operation(summary = "Student login")
    public ResponseEntity<ApiResponse<AuthResponse>> studentLogin(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request, Role.STUDENT);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/staff/login")
    @Operation(summary = "Canteen staff login")
    public ResponseEntity<ApiResponse<AuthResponse>> staffLogin(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request, Role.STAFF);
        return ResponseEntity.ok(ApiResponse.success("Staff login successful", response));
    }

    @PostMapping("/admin/login")
    @Operation(summary = "Admin login")
    public ResponseEntity<ApiResponse<AuthResponse>> adminLogin(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request, Role.ADMIN);
        return ResponseEntity.ok(ApiResponse.success("Admin login successful", response));
    }
}
