package com.hifly.platform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "video_tasks")
@EqualsAndHashCode(callSuper = true)
public class VideoTask extends BaseEntity {
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "task_id", nullable = false, unique = true)
    private String taskId;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String script;
    
    @Column(name = "voice_id", nullable = false)
    private String voiceId;
    
    @Column(name = "avatar_id", nullable = false)
    private String avatarId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.PROCESSING;
    
    @Column(name = "video_url")
    private String videoUrl;
    
    @Column(name = "error_message")
    private String errorMessage;
    
    @Column(name = "credits_used", nullable = false)
    private Integer creditsUsed;
    
    public enum TaskStatus {
        PROCESSING, COMPLETED, FAILED
    }
}