package com.smartcanteen.repository;

import com.smartcanteen.entity.Order;
import com.smartcanteen.entity.OrderStatus;
import com.smartcanteen.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);
    List<Order> findByStudentOrderByOrderDateDesc(Student student);
    List<Order> findByStudent_IdOrderByOrderDateDesc(Long studentId);
    List<Order> findByOrderStatusOrderByOrderDateDesc(OrderStatus status);
    List<Order> findAllByOrderByOrderDateDesc();
    long countByOrderStatus(OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.orderStatus <> com.smartcanteen.entity.OrderStatus.CANCELLED")
    BigDecimal calculateTotalRevenue();
}
