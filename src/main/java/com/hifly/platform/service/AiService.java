package com.hifly.platform.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hifly.platform.entity.VideoScript;
import com.hifly.platform.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {
    
    @Value("${ai.openai.api-key}")
    private String openaiApiKey;
    
    @Value("${ai.openai.base-url}")
    private String openaiBaseUrl;
    
    @Value("${ai.digital-human.api-key}")
    private String digitalHumanApiKey;
    
    @Value("${ai.digital-human.base-url}")
    private String digitalHumanBaseUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 使用AI改写文案内容
     */
    public String rewriteContent(String originalContent, String promptTemplate, VideoScript.ScriptType type) {
        try {
            String systemPrompt = buildSystemPrompt(type);
            String userPrompt = buildUserPrompt(originalContent, promptTemplate);
            
            return callOpenAI(systemPrompt, userPrompt);
        } catch (Exception e) {
            log.error("AI改写文案失败", e);
            throw new BusinessException("AI改写失败，请稍后重试");
        }
    }
    
    /**
     * 生成数字人视频
     */
    public String generateDigitalHumanVideo(String script, String voiceId, String avatarId) {
        try {
            JsonNode request = objectMapper.createObjectNode()
                    .put("script", script)
                    .put("voice_id", voiceId)
                    .put("avatar_id", avatarId);
            
            return callDigitalHumanAPI("/generate-video", objectMapper.writeValueAsString(request));
        } catch (Exception e) {
            log.error("生成数字人视频失败", e);
            throw new BusinessException("视频生成失败，请稍后重试");
        }
    }
    
    /**
     * 检查视频生成状态
     */
    public String checkVideoStatus(String taskId) {
        try {
            return callDigitalHumanAPI("/check-status/" + taskId, "");
        } catch (Exception e) {
            log.error("检查视频状态失败", e);
            throw new BusinessException("状态查询失败");
        }
    }
    
    private String buildSystemPrompt(VideoScript.ScriptType type) {
        switch (type) {
            case DOUYIN:
                return "你是一个专业的抖音文案创作专家，擅长创作吸引人的短视频文案。请帮助用户改写文案，使其更符合抖音平台的特点：简洁有力、富有感染力、容易引起共鸣。";
            case KUAISHOU:
                return "你是一个专业的快手文案创作专家，擅长创作接地气、真实的短视频文案。请帮助用户改写文案，使其更符合快手平台的特点：真实自然、贴近生活、容易产生共鸣。";
            case XIAOHONGSHU:
                return "你是一个专业的小红书文案创作专家，擅长创作精美、有品质感的内容。请帮助用户改写文案，使其更符合小红书平台的特点：精致美好、干货分享、种草推荐。";
            case BILIBILI:
                return "你是一个专业的B站文案创作专家，擅长创作有趣、有深度的视频文案。请帮助用户改写文案，使其更符合B站平台的特点：有趣好玩、知识性强、社区感浓厚。";
            default:
                return "你是一个专业的文案创作专家，请帮助用户改写文案，使其更加优质和吸引人。";
        }
    }
    
    private String buildUserPrompt(String originalContent, String promptTemplate) {
        if (promptTemplate != null && !promptTemplate.isEmpty()) {
            return promptTemplate.replace("{content}", originalContent);
        } else {
            return "请帮我改写以下文案，使其更加吸引人和有感染力：\n\n" + originalContent;
        }
    }
    
    private String callOpenAI(String systemPrompt, String userPrompt) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(openaiBaseUrl + "/v1/chat/completions");
            post.setHeader("Authorization", "Bearer " + openaiApiKey);
            post.setHeader("Content-Type", "application/json");
            
            com.fasterxml.jackson.databind.node.ObjectNode request = objectMapper.createObjectNode();
            request.put("model", "gpt-3.5-turbo");
            request.put("max_tokens", 1000);
            request.put("temperature", 0.7);
            
            com.fasterxml.jackson.databind.node.ArrayNode messages = objectMapper.createArrayNode();
            messages.add(objectMapper.createObjectNode()
                    .put("role", "system")
                    .put("content", systemPrompt));
            messages.add(objectMapper.createObjectNode()
                    .put("role", "user")
                    .put("content", userPrompt));
            
            request.set("messages", messages);
            
            StringEntity entity = new StringEntity(objectMapper.writeValueAsString(request), ContentType.APPLICATION_JSON);
            post.setEntity(entity);
            
            return httpClient.execute(post, response -> {
                if (response.getCode() == 200) {
                    String responseBody = new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                    JsonNode jsonResponse = objectMapper.readTree(responseBody);
                    return jsonResponse.get("choices")
                            .get(0)
                            .get("message")
                            .get("content")
                            .asText();
                } else {
                    throw new RuntimeException("OpenAI API调用失败: " + response.getCode());
                }
            });
        }
    }
    
    private String callDigitalHumanAPI(String endpoint, String requestBody) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(digitalHumanBaseUrl + endpoint);
            post.setHeader("Authorization", "Bearer " + digitalHumanApiKey);
            post.setHeader("Content-Type", "application/json");
            
            if (!requestBody.isEmpty()) {
                StringEntity entity = new StringEntity(requestBody, ContentType.APPLICATION_JSON);
                post.setEntity(entity);
            }
            
            return httpClient.execute(post, response -> {
                if (response.getCode() == 200) {
                    return new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
                } else {
                    throw new RuntimeException("数字人API调用失败: " + response.getCode());
                }
            });
        }
    }
}