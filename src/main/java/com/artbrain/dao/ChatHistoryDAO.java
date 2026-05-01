package com.artbrain.dao;

import com.artbrain.constants.Queries;
import com.artbrain.entity.ChatHistory;
import com.artbrain.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatHistoryDAO {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  private Mapper mapper;

  public void saveChatHistory(String username, String sessionId, String role, String content) {
    jdbcTemplate.update(Queries.INSERT_CHAT_HISTORY, username, sessionId, role, content);
  }

  public List<ChatHistory> loadChatHistoryByUsername(String username) {
    return jdbcTemplate.query(Queries.LOAD_CHAT_HISTORY_BY_USERNAME, mapper::mapChatHistory, username);
  }

  public List<ChatHistory> loadChatHistoryBySession(String username, String sessionId) {
    return jdbcTemplate.query(Queries.LOAD_CHAT_HISTORY_BY_SESSION, mapper::mapChatHistory, username, sessionId);
  }

  public List<String> loadSessionsByUsername(String username) {
    return jdbcTemplate.queryForList(Queries.LOAD_SESSIONS_BY_USERNAME, String.class, username);
  }

  public String getLatestSessionId(String username) {
    try {
      return jdbcTemplate.queryForObject(Queries.LOAD_LATEST_SESSION_ID, String.class, username);
    } catch (Exception e) {
      return null;
    }
  }

  public void deleteChatHistoryByUsername(String username) {
    jdbcTemplate.update(Queries.DELETE_CHAT_HISTORY_BY_USERNAME, username);
  }

  public void deleteChatHistoryBySession(String username, String sessionId) {
    jdbcTemplate.update(Queries.DELETE_CHAT_HISTORY_BY_SESSION, username, sessionId);
  }

  public int countUserMessages(String username) {
    return jdbcTemplate.queryForObject(Queries.COUNT_CHAT_HISTORY_BY_USERNAME, Integer.class, username);
  }

  public int countUserMessagesBySession(String username, String sessionId) {
    try {
      return jdbcTemplate.queryForObject(Queries.COUNT_CHAT_HISTORY_BY_SESSION, Integer.class, username, sessionId);
    } catch (Exception e) {
      return 0;
    }
  }

}
