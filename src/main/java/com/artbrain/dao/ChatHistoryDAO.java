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

  public void saveChatHistory(String username, String role, String content) {
    jdbcTemplate.update(Queries.INSERT_CHAT_HISTORY, username, role, content);
  }

  public List<ChatHistory> loadChatHistoryByUsername(String username) {
    return jdbcTemplate.query(Queries.LOAD_CHAT_HISTORY_BY_USERNAME, mapper::mapChatHistory, username);
  }

  public void deleteChatHistoryByUsername(String username) {
    jdbcTemplate.update(Queries.DELETE_CHAT_HISTORY_BY_USERNAME, username);
  }

  public int countUserMessages(String username) {
    return jdbcTemplate.queryForObject(Queries.COUNT_CHAT_HISTORY_BY_USERNAME, Integer.class, username);
  }

}
