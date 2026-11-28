package com.smartcanteen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "staff")
@PrimaryKeyJoinColumn(name = "user_id")
public class Staff extends User {

    @Column(length = 50)
    private String staffId;

    @Column(length = 50)
    private String designation;

    public Staff() {
        super();
        setRole(Role.STAFF);
    }

    public Staff(String email, String password, String fullName, String phone, String staffId, String designation) {
        super(email, password, fullName, phone, Role.STAFF);
        this.staffId = staffId;
        this.designation = designation;
    }

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
}
