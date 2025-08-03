package com.hifly.platform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "prompt_templates")
@EqualsAndHashCode(callSuper = true)
public class PromptTemplate extends BaseEntity {
    
    @Column(nullable = false, length = 100)
    private String name; // 模板名称
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content; // 提示词内容
    
    @Column(length = 500)
    private String description; // 模板描述
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TemplateCategory category; // 模板分类
    
    @Column(name = "is_system", nullable = false)
    private Boolean isSystem = false; // 是否为系统模板
    
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = true; // 是否公开
    
    @Column(name = "created_by")
    private Long createdBy; // 创建者ID
    
    @Column(name = "usage_count", nullable = false)
    private Integer usageCount = 0; // 使用次数
    
    public enum TemplateCategory {
        DOUYIN, KUAISHOU, XIAOHONGSHU, BILIBILI, MARKETING, EDUCATION, ENTERTAINMENT
    }
}