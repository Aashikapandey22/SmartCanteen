package com.smartcanteen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "user_id")
public class Admin extends User {

    public Admin() {
        super();
        setRole(Role.ADMIN);
    }

    public Admin(String email, String password, String fullName, String phone) {
        super(email, password, fullName, phone, Role.ADMIN);
    }
}
