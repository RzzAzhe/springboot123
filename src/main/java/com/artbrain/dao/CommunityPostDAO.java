package com.artbrain.dao;

import com.artbrain.constants.Queries;
import com.artbrain.entity.CommunityPost;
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
public class CommunityPostDAO {

  private static final Logger logger = LoggerFactory.getLogger(CommunityPostDAO.class);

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

  public Long savePost(String username, String title, String content, String sourceSessionId) {
    try {
      final String filteredTitle = filterEmoji(title);
      final String filteredContent = filterEmoji(content);
      
      KeyHolder keyHolder = new GeneratedKeyHolder();
      jdbcTemplate.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(
            Queries.INSERT_COMMUNITY_POST,
            Statement.RETURN_GENERATED_KEYS
        );
        ps.setString(1, username);
        ps.setString(2, filteredTitle);
        ps.setString(3, filteredContent);
        ps.setString(4, sourceSessionId);
        return ps;
      }, keyHolder);
      
      if (keyHolder.getKeys() != null && keyHolder.getKeys().containsKey("id")) {
        return ((Number) keyHolder.getKeys().get("id")).longValue();
      }
      return null;
    } catch (Exception e) {
      logger.error("Failed to save community post", e);
      return null;
    }
  }

  public List<CommunityPost> findAllPosts() {
    try {
      return jdbcTemplate.query(Queries.LOAD_ALL_POSTS, mapper::mapCommunityPost);
    } catch (Exception e) {
      logger.error("Failed to load all posts", e);
      return java.util.Collections.emptyList();
    }
  }

  public CommunityPost findPostById(Long id) {
    try {
      List<CommunityPost> posts = jdbcTemplate.query(Queries.LOAD_POST_BY_ID, mapper::mapCommunityPost, id);
      if (posts != null && !posts.isEmpty()) {
        return posts.get(0);
      }
      return null;
    } catch (Exception e) {
      logger.error("Failed to load post by id", e);
      return null;
    }
  }

  public List<CommunityPost> findPostsByUsername(String username) {
    try {
      return jdbcTemplate.query(Queries.LOAD_POSTS_BY_USERNAME, mapper::mapCommunityPost, username);
    } catch (Exception e) {
      logger.error("Failed to load posts by username", e);
      return java.util.Collections.emptyList();
    }
  }

  public List<CommunityPost> searchPosts(String keyword) {
    try {
      String searchKeyword = "%" + keyword + "%";
      return jdbcTemplate.query(Queries.SEARCH_POSTS, mapper::mapCommunityPost, searchKeyword, searchKeyword);
    } catch (Exception e) {
      logger.error("Failed to search posts", e);
      return java.util.Collections.emptyList();
    }
  }

  public void incrementViewCount(Long id) {
    try {
      jdbcTemplate.update(Queries.INCREMENT_VIEW_COUNT, id);
    } catch (Exception e) {
      logger.error("Failed to increment view count", e);
    }
  }

  public void incrementCommentCount(Long id) {
    try {
      jdbcTemplate.update(Queries.INCREMENT_COMMENT_COUNT, id);
    } catch (Exception e) {
      logger.error("Failed to increment comment count", e);
    }
  }

  public boolean deletePost(Long id, String username) {
    try {
      int rows = jdbcTemplate.update(Queries.DELETE_POST_BY_ID, id, username);
      return rows > 0;
    } catch (Exception e) {
      logger.error("Failed to delete post", e);
      return false;
    }
  }
}
