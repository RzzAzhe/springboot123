package com.artbrain.constants;

public interface Queries {

  //user table
  String INSERT_NEW_USER = "INSERT INTO users (username, password, role) VALUES (?,?,?);";
  String UPDATE_USER_BY_USERNAME = "UPDATE users SET password=?, role=? WHERE username=?;";
  String DELETE_USER_BY_USERNAME = "DELETE FROM users WHERE username=?;";
  String LOAD_ALL_USERS = "SELECT*FROM users;";
  String LOAD_USER_BY_USERNAME = "SELECT*FROM users WHERE username=?;";
  String UPDATE_USER_PAID_STATUS = "UPDATE users SET is_paid=? WHERE username=?;";

  //chat history table
  String INSERT_CHAT_HISTORY_OLD = "INSERT INTO chat_history (username, role, content) VALUES (?,?,?);";
  String INSERT_CHAT_HISTORY_NEW = "INSERT INTO chat_history (username, session_id, role, content) VALUES (?,?,?,?);";
  String LOAD_CHAT_HISTORY_BY_USERNAME = "SELECT * FROM chat_history WHERE username=? ORDER BY created_at ASC;";
  String LOAD_CHAT_HISTORY_BY_SESSION = "SELECT * FROM chat_history WHERE username=? AND session_id=? ORDER BY created_at ASC;";
  String LOAD_SESSIONS_BY_USERNAME = "SELECT DISTINCT session_id FROM chat_history WHERE username=? ORDER BY MIN(created_at) ASC;";
  String LOAD_LATEST_SESSION_ID = "SELECT session_id FROM chat_history WHERE username=? ORDER BY created_at DESC LIMIT 1;";
  String DELETE_CHAT_HISTORY_BY_USERNAME = "DELETE FROM chat_history WHERE username=?;";
  String DELETE_CHAT_HISTORY_BY_SESSION = "DELETE FROM chat_history WHERE username=? AND session_id=?;";
  String COUNT_CHAT_HISTORY_BY_USERNAME = "SELECT COUNT(*) FROM chat_history WHERE username=? AND role='user';";
  String COUNT_CHAT_HISTORY_BY_SESSION = "SELECT COUNT(*) FROM chat_history WHERE username=? AND session_id=? AND role='user';";

  //courses table
  String LOAD_ALL_COURSES = "SELECT * FROM courses ORDER BY id ASC;";
  String LOAD_COURSE_BY_ID = "SELECT * FROM courses WHERE id=?;";

  //chapters table
  String LOAD_CHAPTERS_BY_COURSE_ID = "SELECT * FROM chapters WHERE course_id=? ORDER BY sort_order ASC;";
  String LOAD_CHAPTER_BY_ID = "SELECT * FROM chapters WHERE id=?;";

  //community_posts table
  String INSERT_COMMUNITY_POST = "INSERT INTO community_posts (username, title, content, source_session_id) VALUES (?,?,?,?);";
  String LOAD_ALL_POSTS = "SELECT * FROM community_posts ORDER BY created_at DESC;";
  String LOAD_POST_BY_ID = "SELECT * FROM community_posts WHERE id=?;";
  String LOAD_POSTS_BY_USERNAME = "SELECT * FROM community_posts WHERE username=? ORDER BY created_at DESC;";
  String SEARCH_POSTS = "SELECT * FROM community_posts WHERE MATCH(title, content) AGAINST(? IN NATURAL LANGUAGE MODE) ORDER BY created_at DESC;";
  String INCREMENT_VIEW_COUNT = "UPDATE community_posts SET view_count = view_count + 1 WHERE id=?;";
  String INCREMENT_COMMENT_COUNT = "UPDATE community_posts SET comment_count = comment_count + 1 WHERE id=?;";
  String DELETE_POST_BY_ID = "DELETE FROM community_posts WHERE id=? AND username=?;";

  //comments table
  String INSERT_COMMENT = "INSERT INTO comments (post_id, username, content) VALUES (?,?,?);";
  String LOAD_COMMENTS_BY_POST_ID = "SELECT * FROM comments WHERE post_id=? ORDER BY created_at ASC;";
  String DELETE_COMMENT_BY_ID = "DELETE FROM comments WHERE id=? AND username=?;";

}
