package com.artbrain.mapper;

import com.artbrain.entity.Chapter;
import com.artbrain.entity.ChatHistory;
import com.artbrain.entity.Comment;
import com.artbrain.entity.CommunityPost;
import com.artbrain.entity.Course;
import com.artbrain.entity.User;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;

@Service
public class Mapper {

  public User mapUser(ResultSet rs, int rowNum) throws SQLException {
    User user = new User();
    user.setUsername(rs.getString("username"));
    user.setPassword(rs.getString("password"));
    user.setRole(rs.getString("role"));
    try {
      user.setPaid(rs.getBoolean("is_paid"));
    } catch (SQLException e) {
      user.setPaid(false);
    }
    return user;
  }

  public ChatHistory mapChatHistory(ResultSet rs, int rowNum) throws SQLException {
    ChatHistory chatHistory = new ChatHistory();
    chatHistory.setId(rs.getLong("id"));
    chatHistory.setUsername(rs.getString("username"));
    
    try {
      chatHistory.setSessionId(rs.getString("session_id"));
    } catch (SQLException e) {
      chatHistory.setSessionId(null);
    }
    
    chatHistory.setRole(rs.getString("role"));
    chatHistory.setContent(rs.getString("content"));
    chatHistory.setCreatedAt(rs.getTimestamp("created_at"));
    return chatHistory;
  }

  public Course mapCourse(ResultSet rs, int rowNum) throws SQLException {
    Course course = new Course();
    course.setId(rs.getLong("id"));
    course.setName(rs.getString("name"));
    course.setDescription(rs.getString("description"));
    course.setImageUrl(rs.getString("image_url"));
    course.setVideoUrl(rs.getString("video_url"));
    return course;
  }

  public Chapter mapChapter(ResultSet rs, int rowNum) throws SQLException {
    Chapter chapter = new Chapter();
    chapter.setId(rs.getLong("id"));
    chapter.setCourseId(rs.getLong("course_id"));
    chapter.setName(rs.getString("name"));
    chapter.setDescription(rs.getString("description"));
    chapter.setSortOrder(rs.getInt("sort_order"));
    return chapter;
  }

  public CommunityPost mapCommunityPost(ResultSet rs, int rowNum) throws SQLException {
    CommunityPost post = new CommunityPost();
    post.setId(rs.getLong("id"));
    post.setUsername(rs.getString("username"));
    post.setTitle(rs.getString("title"));
    post.setContent(rs.getString("content"));
    post.setCreatedAt(rs.getTimestamp("created_at"));
    post.setUpdatedAt(rs.getTimestamp("updated_at"));
    post.setViewCount(rs.getInt("view_count"));
    post.setCommentCount(rs.getInt("comment_count"));
    try {
      post.setSourceSessionId(rs.getString("source_session_id"));
    } catch (SQLException e) {
      post.setSourceSessionId(null);
    }
    return post;
  }

  public Comment mapComment(ResultSet rs, int rowNum) throws SQLException {
    Comment comment = new Comment();
    comment.setId(rs.getLong("id"));
    comment.setPostId(rs.getLong("post_id"));
    comment.setUsername(rs.getString("username"));
    comment.setContent(rs.getString("content"));
    comment.setCreatedAt(rs.getTimestamp("created_at"));
    return comment;
  }

}
