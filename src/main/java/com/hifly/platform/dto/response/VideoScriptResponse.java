package com.hifly.platform.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class VideoScriptResponse {
    private Long id;
    private String title;
    private String originalUrl;
    private String originalContent;
    private String rewrittenContent;
    private String type;
    private String status;
    private Integer creditsUsed;
    private LocalDateTime createdAt;
}