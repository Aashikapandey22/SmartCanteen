package com.smartcanteen.service;

import com.smartcanteen.dto.request.LoginRequest;
import com.smartcanteen.dto.request.StudentRegisterRequest;
import com.smartcanteen.dto.response.AuthResponse;
import com.smartcanteen.entity.Admin;
import com.smartcanteen.entity.Role;
import com.smartcanteen.entity.Staff;
import com.smartcanteen.entity.Student;

public interface AuthService {
    AuthResponse registerStudent(StudentRegisterRequest request);
    AuthResponse login(LoginRequest request, Role expectedRole);
    Staff createStaff(String email, String password, String fullName, String phone, String staffId, String designation);
    Admin createAdmin(String email, String password, String fullName, String phone);
}
