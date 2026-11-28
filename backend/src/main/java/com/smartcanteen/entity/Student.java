package com.smartcanteen.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
@PrimaryKeyJoinColumn(name = "user_id")
public class Student extends User {

    @Column(unique = true, length = 50)
    private String rollNumber;

    @Column(length = 50)
    private String department;

    @Column(length = 20)
    private String semester;

    public Student() {
        super();
        setRole(Role.STUDENT);
    }

    public Student(String email, String password, String fullName, String phone, String rollNumber, String department, String semester) {
        super(email, password, fullName, phone, Role.STUDENT);
        this.rollNumber = rollNumber;
        this.department = department;
        this.semester = semester;
    }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
}
