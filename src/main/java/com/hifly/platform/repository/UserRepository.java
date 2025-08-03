package com.hifly.platform.repository;

import com.hifly.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByReferralCode(String referralCode);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    boolean existsByReferralCode(String referralCode);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.referredBy = :referralCode")
    long countByReferredBy(@Param("referralCode") String referralCode);
}