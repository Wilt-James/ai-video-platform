package com.hifly.platform.repository;

import com.hifly.platform.entity.VideoScript;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VideoScriptRepository extends JpaRepository<VideoScript, Long> {
    
    Page<VideoScript> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    Page<VideoScript> findByUserIdAndTypeOrderByCreatedAtDesc(Long userId, VideoScript.ScriptType type, Pageable pageable);
    
    @Query("SELECT vs FROM VideoScript vs WHERE vs.userId = :userId AND vs.title LIKE %:keyword%")
    Page<VideoScript> findByUserIdAndTitleContaining(@Param("userId") Long userId, @Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT SUM(vs.creditsUsed) FROM VideoScript vs WHERE vs.userId = :userId")
    Integer getTotalCreditsUsedByUser(@Param("userId") Long userId);
}