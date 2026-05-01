package com.artbrain.dao;

import com.artbrain.constants.Queries;
import com.artbrain.entity.ChatHistory;
import com.artbrain.mapper.Mapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatHistoryDAO {

  private static final Logger logger = LoggerFactory.getLogger(ChatHistoryDAO.class);

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  private Mapper mapper;

  private Boolean hasSessionIdColumn = null;

  private boolean hasSessionIdColumn() {
    if (hasSessionIdColumn != null) {
      return hasSessionIdColumn;
    }
    
    try {
      String checkSql = "SELECT COUNT(*) FROM information_schema.columns " +
                         "WHERE table_name = 'chat_history' " +
                         "AND column_name = 'session_id'";
      Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class);
      hasSessionIdColumn = count != null && count > 0;
      
      if (!hasSessionIdColumn) {
        try {
          String addColumnSql = "ALTER TABLE chat_history ADD COLUMN session_id VARCHAR(255)";
          jdbcTemplate.execute(addColumnSql);
          logger.info("Added session_id column to chat_history table");
          
          try {
            String indexSql = "CREATE INDEX idx_session_id ON chat_history(session_id)";
            jdbcTemplate.execute(indexSql);
            logger.info("Created index on session_id column");
          } catch (Exception e2) {
            logger.warn("Failed to create index on session_id: {}", e2.getMessage());
          }
          
          hasSessionIdColumn = true;
        } catch (Exception e1) {
          logger.warn("Failed to add session_id column: {}", e1.getMessage());
        }
      }
    } catch (Exception e) {
      logger.warn("Failed to check for session_id column: {}", e.getMessage());
      hasSessionIdColumn = false;
    }
    
    return hasSessionIdColumn;
  }

  public void saveChatHistory(String username, String sessionId, String role, String content) {
    try {
      if (hasSessionIdColumn() && sessionId != null) {
        jdbcTemplate.update(Queries.INSERT_CHAT_HISTORY_NEW, username, sessionId, role, content);
      } else {
        jdbcTemplate.update(Queries.INSERT_CHAT_HISTORY_OLD, username, role, content);
      }
    } catch (Exception e) {
      logger.warn("Failed to save chat history with session_id, trying old format: {}", e.getMessage());
      try {
        jdbcTemplate.update(Queries.INSERT_CHAT_HISTORY_OLD, username, role, content);
      } catch (Exception e2) {
        logger.error("Failed to save chat history even with old format", e2);
        throw e2;
      }
    }
  }

  public List<ChatHistory> loadChatHistoryByUsername(String username) {
    return jdbcTemplate.query(Queries.LOAD_CHAT_HISTORY_BY_USERNAME, mapper::mapChatHistory, username);
  }

  public List<ChatHistory> loadChatHistoryBySession(String username, String sessionId) {
    if (!hasSessionIdColumn() || "legacy".equals(sessionId)) {
      return loadChatHistoryByUsername(username);
    }
    
    try {
      return jdbcTemplate.query(Queries.LOAD_CHAT_HISTORY_BY_SESSION, mapper::mapChatHistory, username, sessionId);
    } catch (Exception e) {
      logger.warn("Failed to load chat history by session: {}", e.getMessage());
      return new ArrayList<>();
    }
  }

  public List<String> loadSessionsByUsername(String username) {
    if (!hasSessionIdColumn()) {
      List<String> legacySession = new ArrayList<>();
      legacySession.add("legacy");
      return legacySession;
    }
    
    try {
      return jdbcTemplate.queryForList(Queries.LOAD_SESSIONS_BY_USERNAME, String.class, username);
    } catch (Exception e) {
      logger.warn("Failed to load sessions, using legacy mode: {}", e.getMessage());
      List<String> legacySession = new ArrayList<>();
      legacySession.add("legacy");
      return legacySession;
    }
  }

  public String getLatestSessionId(String username) {
    if (!hasSessionIdColumn()) {
      return "legacy";
    }
    
    try {
      return jdbcTemplate.queryForObject(Queries.LOAD_LATEST_SESSION_ID, String.class, username);
    } catch (Exception e) {
      return "legacy";
    }
  }

  public void deleteChatHistoryByUsername(String username) {
    jdbcTemplate.update(Queries.DELETE_CHAT_HISTORY_BY_USERNAME, username);
  }

  public void deleteChatHistoryBySession(String username, String sessionId) {
    if (!hasSessionIdColumn() || "legacy".equals(sessionId)) {
      deleteChatHistoryByUsername(username);
      return;
    }
    
    try {
      jdbcTemplate.update(Queries.DELETE_CHAT_HISTORY_BY_SESSION, username, sessionId);
    } catch (Exception e) {
      logger.warn("Failed to delete chat history by session: {}", e.getMessage());
    }
  }

  public int countUserMessages(String username) {
    return jdbcTemplate.queryForObject(Queries.COUNT_CHAT_HISTORY_BY_USERNAME, Integer.class, username);
  }

  public int countUserMessagesBySession(String username, String sessionId) {
    if (!hasSessionIdColumn() || "legacy".equals(sessionId)) {
      return countUserMessages(username);
    }
    
    try {
      return jdbcTemplate.queryForObject(Queries.COUNT_CHAT_HISTORY_BY_SESSION, Integer.class, username, sessionId);
    } catch (Exception e) {
      return 0;
    }
  }

}
