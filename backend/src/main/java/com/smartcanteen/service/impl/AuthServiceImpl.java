package com.smartcanteen.service.impl;

import com.smartcanteen.dto.request.LoginRequest;
import com.smartcanteen.dto.request.StudentRegisterRequest;
import com.smartcanteen.dto.response.AuthResponse;
import com.smartcanteen.entity.*;
import com.smartcanteen.exception.BadRequestException;
import com.smartcanteen.exception.ResourceNotFoundException;
import com.smartcanteen.repository.*;
import com.smartcanteen.security.JwtUtils;
import com.smartcanteen.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    @Transactional
    public AuthResponse registerStudent(StudentRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered: " + request.getEmail());
        }

        Student student = new Student();
        student.setEmail(request.getEmail());
        student.setPassword(passwordEncoder.encode(request.getPassword()));
        student.setFullName(request.getFullName());
        student.setPhone(request.getPhone());
        student.setRollNumber(request.getRollNumber());
        student.setDepartment(request.getDepartment());
        student.setSemester(request.getSemester());
        student.setRole(Role.STUDENT);

        Student savedStudent = studentRepository.save(student);

        // Initialize empty cart for the student
        Cart cart = new Cart(savedStudent);
        cartRepository.save(cart);

        String token = jwtUtils.generateToken(savedStudent.getEmail(), savedStudent.getRole().name());

        return new AuthResponse(token, savedStudent.getId(), savedStudent.getEmail(),
                savedStudent.getFullName(), savedStudent.getRole(), savedStudent.getRollNumber());
    }

    @Override
    public AuthResponse login(LoginRequest request, Role expectedRole) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        if (expectedRole != null && user.getRole() != expectedRole) {
            throw new BadRequestException("Access denied: You are not authorized as " + expectedRole);
        }

        String extraId = null;
        if (user.getRole() == Role.STUDENT && user instanceof Student s) {
            extraId = s.getRollNumber();
        } else if (user.getRole() == Role.STAFF && user instanceof Staff st) {
            extraId = st.getStaffId();
        }

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());

        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole(), extraId);
    }

    @Override
    @Transactional
    public Staff createStaff(String email, String password, String fullName, String phone, String staffId, String designation) {
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already exists: " + email);
        }
        Staff staff = new Staff(email, passwordEncoder.encode(password), fullName, phone, staffId, designation);
        return staffRepository.save(staff);
    }

    @Override
    @Transactional
    public Admin createAdmin(String email, String password, String fullName, String phone) {
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already exists: " + email);
        }
        Admin admin = new Admin(email, passwordEncoder.encode(password), fullName, phone);
        return userRepository.save(admin);
    }
}
