package com.hifly.platform.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Controller
public class HomeController {
    
    /**
     * 根路径重定向到主页
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/index.html";
    }
    
    /**
     * 处理主页访问
     */
    @GetMapping("/index.html")
    public ResponseEntity<String> index() throws IOException {
        Resource resource = new ClassPathResource("static/index.html");
        if (resource.exists()) {
            try (InputStream inputStream = resource.getInputStream()) {
                String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                return ResponseEntity.ok()
                        .contentType(MediaType.TEXT_HTML)
                        .body(content);
            }
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * 处理登录页面访问
     */
    @GetMapping("/login.html")
    public ResponseEntity<String> login() throws IOException {
        // 登录页面重定向到主页
        return index();
    }
    
    /**
     * 处理工作台页面访问
     */
    @GetMapping("/dashboard.html")
    public ResponseEntity<String> dashboard() throws IOException {
        Resource resource = new ClassPathResource("static/dashboard.html");
        if (resource.exists()) {
            try (InputStream inputStream = resource.getInputStream()) {
                String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                return ResponseEntity.ok()
                        .contentType(MediaType.TEXT_HTML)
                        .body(content);
            }
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * 处理JS文件访问
     */
    @GetMapping("/js/{filename}")
    public ResponseEntity<String> jsFile(@PathVariable String filename) throws IOException {
        Resource resource = new ClassPathResource("static/js/" + filename);
        if (resource.exists()) {
            try (InputStream inputStream = resource.getInputStream()) {
                String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                return ResponseEntity.ok()
                        .contentType(MediaType.valueOf("application/javascript"))
                        .body(content);
            }
        }
        return ResponseEntity.notFound().build();
    }
}