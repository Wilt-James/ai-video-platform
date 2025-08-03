package com.hifly.platform.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GenerateVideoRequest {
    
    @NotBlank(message = "脚本内容不能为空")
    private String script;
    
    @NotBlank(message = "声音ID不能为空")
    private String voiceId;
    
    @NotBlank(message = "头像ID不能为空")
    private String avatarId;
}