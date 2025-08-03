package com.hifly.platform.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ExtractTextRequest {
    
    @NotBlank(message = "视频链接不能为空")
    private String url;
    
    @NotBlank(message = "标题不能为空")
    private String title;
}