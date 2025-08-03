package com.hifly.platform.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VideoTaskResponse {
    private String taskId;
    private String status;
    private String script;
    private String videoUrl;
    private String errorMessage;
    private Integer creditsUsed;
    private LocalDateTime createdAt;
}