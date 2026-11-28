package com.smartcanteen.controller;

import com.smartcanteen.dto.response.ApiResponse;
import com.smartcanteen.dto.response.StudentResponse;
import com.smartcanteen.entity.Student;
import com.smartcanteen.entity.User;
import com.smartcanteen.exception.ResourceNotFoundException;
import com.smartcanteen.repository.StudentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Student Profile", description = "Student Profile Details & Updates")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get current student profile")
    public ResponseEntity<ApiResponse<StudentResponse>> getProfile(@AuthenticationPrincipal User user) {
        Student student = studentRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        StudentResponse response = new StudentResponse(student.getId(), student.getEmail(), student.getFullName(), student.getPhone(), student.getRollNumber(), student.getDepartment(), student.getSemester(), student.getCreatedAt());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", response));
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Update current student profile")
    public ResponseEntity<ApiResponse<StudentResponse>> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, String> body) {
        Student student = studentRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (body.containsKey("fullName")) student.setFullName(body.get("fullName"));
        if (body.containsKey("phone")) student.setPhone(body.get("phone"));
        if (body.containsKey("department")) student.setDepartment(body.get("department"));
        if (body.containsKey("semester")) student.setSemester(body.get("semester"));

        Student updated = studentRepository.save(student);
        StudentResponse response = new StudentResponse(updated.getId(), updated.getEmail(), updated.getFullName(), updated.getPhone(), updated.getRollNumber(), updated.getDepartment(), updated.getSemester(), updated.getCreatedAt());
        return ResponseEntity.ok(ApiResponse.success("Profile updated", response));
    }
}
