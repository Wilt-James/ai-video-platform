package com.hifly.platform.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RewriteScriptRequest {
    
    @NotNull(message = "文案ID不能为空")
    private Long scriptId;
    
    private String promptTemplate; // 提示词模板
}