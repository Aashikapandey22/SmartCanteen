package com.smartcanteen.controller;

import com.smartcanteen.dto.response.ApiResponse;
import com.smartcanteen.dto.response.DashboardStatsResponse;
import com.smartcanteen.dto.response.StaffResponse;
import com.smartcanteen.dto.response.StudentResponse;
import com.smartcanteen.entity.Role;
import com.smartcanteen.entity.Staff;
import com.smartcanteen.entity.Student;
import com.smartcanteen.entity.User;
import com.smartcanteen.repository.StaffRepository;
import com.smartcanteen.repository.StudentRepository;
import com.smartcanteen.repository.UserRepository;
import com.smartcanteen.service.AuthService;
import com.smartcanteen.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Management", description = "Admin Dashboard, User Management, Reports")
public class AdminController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private AuthService authService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    @Operation(summary = "Admin dashboard overview and sales reports")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard statistics", orderService.getDashboardStats()));
    }

    @GetMapping("/students")
    @Operation(summary = "Get list of all registered students")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getAllStudents() {
        List<StudentResponse> students = studentRepository.findAll().stream()
                .map(s -> new StudentResponse(s.getId(), s.getEmail(), s.getFullName(), s.getPhone(), s.getRollNumber(), s.getDepartment(), s.getSemester(), s.getCreatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Students list", students));
    }

    @GetMapping("/staff")
    @Operation(summary = "Get list of all canteen staff")
    public ResponseEntity<ApiResponse<List<StaffResponse>>> getAllStaff() {
        List<StaffResponse> staff = staffRepository.findAll().stream()
                .map(s -> new StaffResponse(s.getId(), s.getEmail(), s.getFullName(), s.getPhone(), s.getStaffId(), s.getDesignation(), s.getCreatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Staff list", staff));
    }

    @PostMapping("/staff")
    @Operation(summary = "Add new staff member")
    public ResponseEntity<ApiResponse<StaffResponse>> addStaff(@RequestBody Map<String, String> body) {
        Staff staff = authService.createStaff(
                body.get("email"),
                body.get("password"),
                body.get("fullName"),
                body.get("phone"),
                body.get("staffId"),
                body.get("designation")
        );
        StaffResponse response = new StaffResponse(staff.getId(), staff.getEmail(), staff.getFullName(), staff.getPhone(), staff.getStaffId(), staff.getDesignation(), staff.getCreatedAt());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Staff member created", response));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Delete user account")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }
}
