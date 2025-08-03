package com.hifly.platform.repository;

import com.hifly.platform.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    Page<Order> findByReferrerIdOrderByCreatedAtDesc(Long referrerId, Pageable pageable);
    
    @Query("SELECT SUM(o.commissionAmount) FROM Order o WHERE o.referrerId = :referrerId AND o.status = 'PAID'")
    BigDecimal getTotalCommissionByReferrer(@Param("referrerId") Long referrerId);
    
    @Query("SELECT SUM(o.amount) FROM Order o WHERE o.userId = :userId AND o.status = 'PAID' AND o.paymentTime BETWEEN :startTime AND :endTime")
    BigDecimal getTotalAmountByUserAndDateRange(@Param("userId") Long userId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}