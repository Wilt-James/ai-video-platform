package com.hifly.platform.service;

import com.hifly.platform.dto.request.ExtractTextRequest;
import com.hifly.platform.dto.request.RewriteScriptRequest;
import com.hifly.platform.dto.response.VideoScriptResponse;
import com.hifly.platform.entity.VideoScript;
import com.hifly.platform.exception.BusinessException;
import com.hifly.platform.repository.VideoScriptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoScriptService {
    
    private final VideoScriptRepository videoScriptRepository;
    private final UserService userService;
    private final AiService aiService;
    
    @Value("${business.credits.text-extraction-cost}")
    private Integer textExtractionCost;
    
    @Value("${business.credits.ai-rewrite-cost}")
    private Integer aiRewriteCost;
    
    @Transactional
    public VideoScriptResponse extractTextFromUrl(Long userId, ExtractTextRequest request) {
        // 检查算力余额
        userService.deductCredits(userId, BigDecimal.valueOf(textExtractionCost));
        
        try {
            // 解析视频平台类型
            VideoScript.ScriptType scriptType = detectPlatformType(request.getUrl());
            
            // 提取文本内容 (这里需要实现具体的视频文案提取逻辑)
            String extractedText = extractTextFromVideoUrl(request.getUrl(), scriptType);
            
            VideoScript script = new VideoScript();
            script.setUserId(userId);
            script.setTitle(request.getTitle());
            script.setOriginalUrl(request.getUrl());
            script.setOriginalContent(extractedText);
            script.setType(scriptType);
            script.setCreditsUsed(textExtractionCost);
            
            script = videoScriptRepository.save(script);
            log.info("用户 {} 提取视频文案成功, scriptId: {}", userId, script.getId());
            
            return convertToResponse(script);
        } catch (Exception e) {
            // 如果失败，返还算力
            userService.addCredits(userId, BigDecimal.valueOf(textExtractionCost));
            throw new BusinessException("文案提取失败: " + e.getMessage());
        }
    }
    
    @Transactional
    public VideoScriptResponse rewriteScript(Long userId, RewriteScriptRequest request) {
        userService.deductCredits(userId, BigDecimal.valueOf(aiRewriteCost));
        
        try {
            VideoScript script = videoScriptRepository.findById(request.getScriptId())
                    .orElseThrow(() -> new BusinessException("文案不存在"));
            
            if (!script.getUserId().equals(userId)) {
                throw new BusinessException("无权限操作该文案");
            }
            
            // 使用AI改写文案
            String rewrittenContent = aiService.rewriteContent(
                    script.getOriginalContent(), 
                    request.getPromptTemplate(),
                    script.getType()
            );
            
            script.setRewrittenContent(rewrittenContent);
            script.setPromptTemplate(request.getPromptTemplate());
            script.setCreditsUsed(script.getCreditsUsed() + aiRewriteCost);
            
            script = videoScriptRepository.save(script);
            log.info("用户 {} AI改写文案成功, scriptId: {}", userId, script.getId());
            
            return convertToResponse(script);
        } catch (Exception e) {
            userService.addCredits(userId, BigDecimal.valueOf(aiRewriteCost));
            throw new BusinessException("文案改写失败: " + e.getMessage());
        }
    }
    
    public Page<VideoScriptResponse> getUserScripts(Long userId, VideoScript.ScriptType type, Pageable pageable) {
        Page<VideoScript> scripts;
        if (type != null) {
            scripts = videoScriptRepository.findByUserIdAndTypeOrderByCreatedAtDesc(userId, type, pageable);
        } else {
            scripts = videoScriptRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        }
        
        return scripts.map(this::convertToResponse);
    }
    
    public VideoScriptResponse getScript(Long userId, Long scriptId) {
        VideoScript script = videoScriptRepository.findById(scriptId)
                .orElseThrow(() -> new BusinessException("文案不存在"));
        
        if (!script.getUserId().equals(userId)) {
            throw new BusinessException("无权限访问该文案");
        }
        
        return convertToResponse(script);
    }
    
    private VideoScript.ScriptType detectPlatformType(String url) {
        if (url.contains("douyin.com") || url.contains("tiktok.com")) {
            return VideoScript.ScriptType.DOUYIN;
        } else if (url.contains("kuaishou.com")) {
            return VideoScript.ScriptType.KUAISHOU;
        } else if (url.contains("xiaohongshu.com") || url.contains("xhs.com")) {
            return VideoScript.ScriptType.XIAOHONGSHU;
        } else if (url.contains("bilibili.com")) {
            return VideoScript.ScriptType.BILIBILI;
        } else {
            return VideoScript.ScriptType.CUSTOM;
        }
    }
    
    private String extractTextFromVideoUrl(String url, VideoScript.ScriptType type) {
        // TODO: 实现具体的视频文案提取逻辑
        // 这里需要根据不同平台的API或爬虫逻辑来提取视频文案
        // 示例实现
        switch (type) {
            case DOUYIN:
                return extractDouyinText(url);
            case KUAISHOU:
                return extractKuaishouText(url);
            case XIAOHONGSHU:
                return extractXiaohongshuText(url);
            case BILIBILI:
                return extractBilibiliText(url);
            default:
                throw new BusinessException("暂不支持该平台的文案提取");
        }
    }
    
    private String extractDouyinText(String url) {
        // 抖音文案提取实现
        try {
            // 这里可以调用抖音开放平台API或使用爬虫技术
            // 示例实现：通过正则表达式或API提取文案
            log.info("开始提取抖音文案，URL: {}", url);
            
            // 模拟提取过程
            return "🔥这个技巧太实用了！学会这一招，效率提升300%！小伙伴们赶紧试试看～ #实用技巧 #干货分享 #必学";
        } catch (Exception e) {
            log.error("抖音文案提取失败", e);
            throw new BusinessException("抖音文案提取失败");
        }
    }
    
    private String extractKuaishouText(String url) {
        // 快手文案提取实现
        try {
            log.info("开始提取快手文案，URL: {}", url);
            
            // 模拟提取过程
            return "老铁们，这个方法真的太好用了！我用了之后效果立竿见影，大家一定要试试。记得双击关注哦！";
        } catch (Exception e) {
            log.error("快手文案提取失败", e);
            throw new BusinessException("快手文案提取失败");
        }
    }
    
    private String extractXiaohongshuText(String url) {
        // 小红书文案提取实现
        try {
            log.info("开始提取小红书文案，URL: {}", url);
            
            // 模拟提取过程
            return "姐妹们！今天分享一个超实用的小技巧✨\n\n用了这个方法之后，我的效率真的提升了好多！\n\n💡步骤很简单：\n1️⃣ ...\n2️⃣ ...\n3️⃣ ...\n\n#干货分享 #实用技巧 #效率提升";
        } catch (Exception e) {
            log.error("小红书文案提取失败", e);
            throw new BusinessException("小红书文案提取失败");
        }
    }
    
    private String extractBilibiliText(String url) {
        // B站文案提取实现
        try {
            log.info("开始提取B站文案，URL: {}", url);
            
            // 模拟提取过程
            return "大家好，今天给大家分享一个超级实用的技巧！这个方法我研究了很久，终于找到了最佳方案。\n\n视频内容：\n- 原理讲解\n- 实操演示\n- 注意事项\n\n如果觉得有用的话，记得一键三连哦！";
        } catch (Exception e) {
            log.error("B站文案提取失败", e);
            throw new BusinessException("B站文案提取失败");
        }
    }
    
    private VideoScriptResponse convertToResponse(VideoScript script) {
        return VideoScriptResponse.builder()
                .id(script.getId())
                .title(script.getTitle())
                .originalUrl(script.getOriginalUrl())
                .originalContent(script.getOriginalContent())
                .rewrittenContent(script.getRewrittenContent())
                .type(script.getType().name())
                .status(script.getStatus().name())
                .creditsUsed(script.getCreditsUsed())
                .createdAt(script.getCreatedAt())
                .build();
    }
}