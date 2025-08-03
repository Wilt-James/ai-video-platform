package com.hifly.platform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "video_scripts")
@EqualsAndHashCode(callSuper = true)
public class VideoScript extends BaseEntity {
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(name = "original_url")
    private String originalUrl; // 原始视频链接
    
    @Column(name = "original_content", columnDefinition = "TEXT")
    private String originalContent; // 提取的原始文案
    
    @Column(name = "rewritten_content", columnDefinition = "TEXT")
    private String rewrittenContent; // AI改写后的文案
    
    @Column(name = "prompt_template", columnDefinition = "TEXT")
    private String promptTemplate; // 使用的提示词模板
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScriptType type; // 文案类型
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScriptStatus status = ScriptStatus.DRAFT;
    
    @Column(name = "credits_used")
    private Integer creditsUsed = 0; // 消耗的算力
    
    @Column(columnDefinition = "TEXT")
    private String tags; // 标签，用逗号分隔
    
    public enum ScriptType {
        DOUYIN, KUAISHOU, XIAOHONGSHU, BILIBILI, CUSTOM
    }
    
    public enum ScriptStatus {
        DRAFT, PUBLISHED, ARCHIVED
    }
}