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

}
