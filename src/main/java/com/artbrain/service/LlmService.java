package com.artbrain.service;

import com.artbrain.config.LlmProperties;
import com.artbrain.dao.ChatHistoryDAO;
import com.artbrain.dto.ChatCompletionRequest;
import com.artbrain.dto.ChatCompletionResponse;
import com.artbrain.dto.ChatMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LlmService {

    private static final Logger logger = LoggerFactory.getLogger(LlmService.class);

    private static final String SYSTEM_PROMPT = "你是一个专业的Spring Boot技术专家。请精准回答用户关于Spring Boot的问题。" +
            "你的回答应该：1) 准确专业，基于Spring Boot官方文档和最佳实践；" +
            "2) 清晰易懂，用简洁的语言解释技术概念；" +
            "3) 如果用户的问题与Spring Boot无关，请礼貌地说明你专注于Spring Boot相关问题的解答；" +
            "4) 如果问题涉及代码示例，请提供完整、可运行的代码片段。" +
            "请始终使用中文回答用户的问题。";

    @Autowired
    private LlmProperties llmProperties;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ChatHistoryDAO chatHistoryDAO;

    private Map<String, List<ChatMessage>> userConversationHistory = new ConcurrentHashMap<>();
    private Map<String, String> userCurrentSessionId = new ConcurrentHashMap<>();

    private String generateSessionId() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        return "session_" + sdf.format(new Date()) + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private List<ChatMessage> getConversationHistory(String username) {
        return userConversationHistory.computeIfAbsent(username, k -> new ArrayList<>());
    }

    private String getCurrentSessionId(String username) {
        return userCurrentSessionId.get(username);
    }

    private void setCurrentSessionId(String username, String sessionId) {
        if (sessionId == null) {
            userCurrentSessionId.remove(username);
        } else {
            userCurrentSessionId.put(username, sessionId);
        }
    }

    public String chat(String userMessage, String username) {
        if (!llmProperties.isConfigured()) {
            return "抱歉，大模型服务尚未配置。请在 application.properties 文件中填入您的 Kimi API Key。";
        }

        List<ChatMessage> conversationHistory = getConversationHistory(username);
        String currentSessionId = getCurrentSessionId(username);

        if (currentSessionId == null) {
            currentSessionId = generateSessionId();
            setCurrentSessionId(username, currentSessionId);
        }

        if (conversationHistory.isEmpty()) {
            conversationHistory.add(new ChatMessage("system", SYSTEM_PROMPT));
        }

        conversationHistory.add(new ChatMessage("user", userMessage));
        
        if (username != null && !username.isEmpty()) {
            chatHistoryDAO.saveChatHistory(username, currentSessionId, "user", userMessage);
        }

        try {
            String url = llmProperties.getBaseUrl() + "/chat/completions";

            ChatCompletionRequest request = new ChatCompletionRequest(
                    llmProperties.getModel(),
                    new ArrayList<>(conversationHistory)
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + llmProperties.getApiKey());

            HttpEntity<ChatCompletionRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<ChatCompletionResponse> response = restTemplate.postForEntity(
                    url,
                    entity,
                    ChatCompletionResponse.class
            );

            if (response.getBody() != null && response.getBody().getChoices() != null && !response.getBody().getChoices().isEmpty()) {
                ChatMessage assistantMessage = response.getBody().getChoices().get(0).getMessage();
                conversationHistory.add(assistantMessage);
                
                if (username != null && !username.isEmpty()) {
                    chatHistoryDAO.saveChatHistory(username, currentSessionId, "assistant", assistantMessage.getContent());
                }
                
                return assistantMessage.getContent();
            } else {
                logger.error("API 返回的响应格式不正确: {}", response);
                return "抱歉，处理您的请求时出现了错误。请稍后重试。";
            }
        } catch (Exception e) {
            logger.error("调用大模型 API 时发生错误", e);
            conversationHistory.remove(conversationHistory.size() - 1);
            return "抱歉，调用大模型服务时发生错误: " + e.getMessage();
        }
    }

    public void clearCurrentSession(String username) {
        userConversationHistory.remove(username);
        setCurrentSessionId(username, null);
    }

    public void clearAllHistory(String username) {
        userConversationHistory.remove(username);
        setCurrentSessionId(username, null);
        if (username != null && !username.isEmpty()) {
            chatHistoryDAO.deleteChatHistoryByUsername(username);
        }
    }

    public List<ChatMessage> loadHistoryFromDatabase(String username) {
        List<com.artbrain.entity.ChatHistory> historyList = chatHistoryDAO.loadChatHistoryByUsername(username);
        List<ChatMessage> messages = new ArrayList<>();
        
        messages.add(new ChatMessage("system", SYSTEM_PROMPT));
        
        for (com.artbrain.entity.ChatHistory history : historyList) {
            messages.add(new ChatMessage(history.getRole(), history.getContent()));
        }
        
        return messages;
    }

    public List<String> getAllSessions(String username) {
        return chatHistoryDAO.loadSessionsByUsername(username);
    }

    public List<com.artbrain.entity.ChatHistory> getSessionHistory(String username, String sessionId) {
        return chatHistoryDAO.loadChatHistoryBySession(username, sessionId);
    }

    public String getCurrentSessionIdForUser(String username) {
        return getCurrentSessionId(username);
    }

    public boolean hasActiveSession(String username) {
        String sessionId = getCurrentSessionId(username);
        if (sessionId == null) {
            return false;
        }
        List<ChatMessage> history = getConversationHistory(username);
        return history != null && history.size() > 1;
    }

    public List<ChatMessage> getActiveSessionMessages(String username) {
        List<ChatMessage> history = getConversationHistory(username);
        if (history == null || history.isEmpty()) {
            return new ArrayList<>();
        }
        return history.stream()
                .filter(msg -> !"system".equals(msg.getRole()))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<com.artbrain.entity.ChatHistory> getLastSessionHistory(String username) {
        List<String> sessions = chatHistoryDAO.loadSessionsByUsername(username);
        if (sessions == null || sessions.isEmpty()) {
            return new ArrayList<>();
        }
        String lastSessionId = sessions.get(sessions.size() - 1);
        return chatHistoryDAO.loadChatHistoryBySession(username, lastSessionId);
    }
}
