package com.artbrain.controller;

import com.artbrain.dto.ChatMessage;
import com.artbrain.entity.ChatHistory;
import com.artbrain.service.LlmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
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
        String username = getCurrentUsername();
        llmService.clearCurrentSession(username);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "当前会话已清除");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/current-session")
    public ResponseEntity<Map<String, Object>> getCurrentSession() {
        String username = getCurrentUsername();
        try {
            List<ChatMessage> activeMessages = llmService.getActiveSessionMessages(username);
            
            if (activeMessages != null && !activeMessages.isEmpty()) {
                List<Map<String, Object>> messageList = new ArrayList<>();
                for (ChatMessage msg : activeMessages) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("role", msg.getRole());
                    item.put("content", msg.getContent());
                    messageList.add(item);
                }
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("hasActiveSession", true);
                response.put("messages", messageList);
                return ResponseEntity.ok(response);
            }
            
            List<com.artbrain.entity.ChatHistory> lastSession = llmService.getLastSessionHistory(username);
            
            if (lastSession != null && !lastSession.isEmpty()) {
                List<Map<String, Object>> messageList = lastSession.stream()
                    .filter(msg -> !"system".equals(msg.getRole()))
                    .map(msg -> {
                        Map<String, Object> item = new HashMap<>();
                        item.put("role", msg.getRole());
                        item.put("content", msg.getContent());
                        return item;
                    })
                    .collect(java.util.stream.Collectors.toList());
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("hasActiveSession", true);
                response.put("messages", messageList);
                return ResponseEntity.ok(response);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("hasActiveSession", false);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取当前会话时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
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

    @GetMapping("/sessions")
    public ResponseEntity<Map<String, Object>> getSessions() {
        String username = getCurrentUsername();
        try {
            List<String> sessions = llmService.getAllSessions(username);
            List<Map<String, Object>> sessionList = new ArrayList<>();
            
            for (int i = 0; i < sessions.size(); i++) {
                String sessionId = sessions.get(i);
                List<ChatHistory> sessionHistory = llmService.getSessionHistory(username, sessionId);
                
                if (sessionHistory.isEmpty()) {
                    continue;
                }
                
                Map<String, Object> sessionInfo = new HashMap<>();
                sessionInfo.put("sessionId", sessionId);
                sessionInfo.put("index", i + 1);
                
                ChatHistory firstMessage = sessionHistory.stream()
                    .filter(msg -> "user".equals(msg.getRole()))
                    .findFirst()
                    .orElse(null);
                
                if (firstMessage != null) {
                    String title = firstMessage.getContent();
                    if (title.length() > 30) {
                        title = title.substring(0, 30) + "...";
                    }
                    sessionInfo.put("title", title);
                    sessionInfo.put("createdAt", firstMessage.getCreatedAt());
                } else {
                    sessionInfo.put("title", "会话 " + (i + 1));
                    sessionInfo.put("createdAt", sessionHistory.get(0).getCreatedAt());
                }
                
                sessionInfo.put("messageCount", sessionHistory.size());
                sessionList.add(sessionInfo);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("sessions", sessionList);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取会话列表时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSessionHistory(@PathVariable String sessionId) {
        String username = getCurrentUsername();
        try {
            List<ChatHistory> history = llmService.getSessionHistory(username, sessionId);
            
            List<Map<String, Object>> historyList = history.stream()
                .filter(msg -> !"system".equals(msg.getRole()))
                .map(msg -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("role", msg.getRole());
                    item.put("content", msg.getContent());
                    item.put("createdAt", msg.getCreatedAt());
                    return item;
                })
                .collect(java.util.stream.Collectors.toList());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("history", historyList);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取会话历史时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
