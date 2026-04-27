package com.artbrain.controller;

import com.artbrain.entity.ChatHistory;
import com.artbrain.service.LlmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private LlmService llmService;

    private String getCurrentUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String username = getCurrentUsername();
        
        if (message == null || message.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "消息不能为空");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            String response = llmService.chat(message, username);
            Map<String, Object> successResponse = new HashMap<>();
            successResponse.put("success", true);
            successResponse.put("message", response);
            return ResponseEntity.ok(successResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "处理请求时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/clear-session")
    public ResponseEntity<Map<String, Object>> clearCurrentSession() {
        llmService.clearCurrentSession();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "当前会话已清除");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/clear-all")
    public ResponseEntity<Map<String, Object>> clearAllHistory() {
        String username = getCurrentUsername();
        llmService.clearAllHistory(username);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "所有历史对话已清除");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getHistory() {
        String username = getCurrentUsername();
        try {
            List<ChatHistory> history = llmService.loadHistoryFromDatabase(username).stream()
                .filter(msg -> !"system".equals(msg.getRole()))
                .map(msg -> {
                    ChatHistory historyItem = new ChatHistory();
                    historyItem.setRole(msg.getRole());
                    historyItem.setContent(msg.getContent());
                    return historyItem;
                })
                .collect(java.util.stream.Collectors.toList());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("history", history);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取历史对话时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
