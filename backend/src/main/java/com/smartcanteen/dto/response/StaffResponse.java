package com.smartcanteen.dto.response;

import java.time.LocalDateTime;

public class StaffResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private String staffId;
    private String designation;
    private LocalDateTime createdAt;

    public StaffResponse() {}

    public StaffResponse(Long id, String email, String fullName, String phone, String staffId, String designation, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.phone = phone;
        this.staffId = staffId;
        this.designation = designation;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
