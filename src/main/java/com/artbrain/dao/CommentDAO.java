package com.artbrain.dao;

import com.artbrain.constants.Queries;
import com.artbrain.entity.Comment;
import com.artbrain.mapper.Mapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Service
public class CommentDAO {

  private static final Logger logger = LoggerFactory.getLogger(CommentDAO.class);

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  private Mapper mapper;

  private String filterEmoji(String input) {
    if (input == null) {
      return null;
    }
    return input.replaceAll("[\\uD83C-\\uDBFF][\\uDC00-\\uDFFF]", "")
                .replaceAll("[\\u2600-\\u26FF]|[\\u2700-\\u27BF]", "");
  }

  public Long saveComment(Long postId, String username, String content) {
    try {
      final String filteredContent = filterEmoji(content);
      
      KeyHolder keyHolder = new GeneratedKeyHolder();
      jdbcTemplate.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(
            Queries.INSERT_COMMENT,
            Statement.RETURN_GENERATED_KEYS
        );
        ps.setLong(1, postId);
        ps.setString(2, username);
        ps.setString(3, filteredContent);
        return ps;
      }, keyHolder);
      
      if (keyHolder.getKeys() != null && keyHolder.getKeys().containsKey("id")) {
        return ((Number) keyHolder.getKeys().get("id")).longValue();
      }
      return null;
    } catch (Exception e) {
      logger.error("Failed to save comment", e);
      return null;
    }
  }

  public List<Comment> findCommentsByPostId(Long postId) {
    try {
      return jdbcTemplate.query(Queries.LOAD_COMMENTS_BY_POST_ID, mapper::mapComment, postId);
    } catch (Exception e) {
      logger.error("Failed to load comments by post id", e);
      return java.util.Collections.emptyList();
    }
  }

  public boolean deleteComment(Long id, String username) {
    try {
      int rows = jdbcTemplate.update(Queries.DELETE_COMMENT_BY_ID, id, username);
      return rows > 0;
    } catch (Exception e) {
      logger.error("Failed to delete comment", e);
      return false;
    }
  }
}
