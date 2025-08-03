package com.hifly.platform.repository;

import com.hifly.platform.entity.Withdrawal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {
    
    Page<Withdrawal> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}