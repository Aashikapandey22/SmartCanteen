package com.smartcanteen.repository;

import com.smartcanteen.entity.Cart;
import com.smartcanteen.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByStudent(Student student);
    Optional<Cart> findByStudent_Id(Long studentId);
}
