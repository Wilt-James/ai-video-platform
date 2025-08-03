package com.hifly.platform.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hifly.platform.dto.request.GenerateVideoRequest;
import com.hifly.platform.dto.response.VideoTaskResponse;
import com.hifly.platform.entity.VideoTask;
import com.hifly.platform.exception.BusinessException;
import com.hifly.platform.repository.VideoTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DigitalHumanService {
    
    private final VideoTaskRepository videoTaskRepository;
    private final UserService userService;
    private final AiService aiService;
    
    @Value("${business.credits.video-generation-cost}")
    private Integer videoGenerationCost;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Transactional
    public VideoTaskResponse generateVideo(Long userId, GenerateVideoRequest request) {
        // 检查算力余额
        userService.deductCredits(userId, BigDecimal.valueOf(videoGenerationCost));
        
        try {
            // 调用数字人API生成视频
            String taskResult = aiService.generateDigitalHumanVideo(
                    request.getScript(),
                    request.getVoiceId(),
                    request.getAvatarId()
            );
            
            JsonNode result = objectMapper.readTree(taskResult);
            String taskId = result.get("task_id").asText();
            
            // 保存任务记录
            VideoTask task = new VideoTask();
            task.setUserId(userId);
            task.setTaskId(taskId);
            task.setScript(request.getScript());
            task.setVoiceId(request.getVoiceId());
            task.setAvatarId(request.getAvatarId());
            task.setCreditsUsed(videoGenerationCost);
            task.setStatus(VideoTask.TaskStatus.PROCESSING);
            
            task = videoTaskRepository.save(task);
            
            log.info("用户 {} 开始生成数字人视频, taskId: {}", userId, taskId);
            
            return VideoTaskResponse.builder()
                    .taskId(taskId)
                    .status(task.getStatus().name())
                    .script(task.getScript())
                    .creditsUsed(task.getCreditsUsed())
                    .build();
                    
        } catch (Exception e) {
            // 失败时返还算力
            userService.addCredits(userId, BigDecimal.valueOf(videoGenerationCost));
            throw new BusinessException("视频生成失败: " + e.getMessage());
        }
    }
    
    public VideoTaskResponse getTaskStatus(Long userId, String taskId) {
        VideoTask task = videoTaskRepository.findByUserIdAndTaskId(userId, taskId)
                .orElseThrow(() -> new BusinessException("任务不存在"));
        
        try {
            // 查询任务状态
            String statusResult = aiService.checkVideoStatus(taskId);
            JsonNode result = objectMapper.readTree(statusResult);
            
            String status = result.get("status").asText();
            String videoUrl = result.has("video_url") ? result.get("video_url").asText() : null;
            
            // 更新任务状态
            if ("completed".equals(status)) {
                task.setStatus(VideoTask.TaskStatus.COMPLETED);
                task.setVideoUrl(videoUrl);
            } else if ("failed".equals(status)) {
                task.setStatus(VideoTask.TaskStatus.FAILED);
                task.setErrorMessage(result.has("error") ? result.get("error").asText() : "未知错误");
            }
            
            videoTaskRepository.save(task);
            
            return VideoTaskResponse.builder()
                    .taskId(task.getTaskId())
                    .status(task.getStatus().name())
                    .script(task.getScript())
                    .videoUrl(task.getVideoUrl())
                    .errorMessage(task.getErrorMessage())
                    .creditsUsed(task.getCreditsUsed())
                    .createdAt(task.getCreatedAt())
                    .build();
                    
        } catch (Exception e) {
            log.error("查询视频任务状态失败", e);
            throw new BusinessException("查询失败，请稍后重试");
        }
    }
    
    public List<JsonNode> getAvailableAvatars() {
        // TODO: 从数字人API获取可用的头像列表
        return List.of(
                objectMapper.createObjectNode()
                        .put("id", "avatar_1")
                        .put("name", "专业女性")
                        .put("preview", "https://example.com/avatar1.jpg"),
                objectMapper.createObjectNode()
                        .put("id", "avatar_2")
                        .put("name", "商务男性")
                        .put("preview", "https://example.com/avatar2.jpg")
        );
    }
    
    public List<JsonNode> getAvailableVoices() {
        // TODO: 从数字人API获取可用的声音列表
        return List.of(
                objectMapper.createObjectNode()
                        .put("id", "voice_1")
                        .put("name", "甜美女声")
                        .put("language", "zh-CN"),
                objectMapper.createObjectNode()
                        .put("id", "voice_2")
                        .put("name", "磁性男声")
                        .put("language", "zh-CN")
        );
    }
}