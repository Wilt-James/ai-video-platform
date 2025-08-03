package com.hifly.platform.repository;

import com.hifly.platform.entity.VideoTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VideoTaskRepository extends JpaRepository<VideoTask, Long> {
    
    Optional<VideoTask> findByUserIdAndTaskId(Long userId, String taskId);
    
    Page<VideoTask> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}