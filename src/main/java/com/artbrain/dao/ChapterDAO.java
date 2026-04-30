package com.artbrain.dao;

import com.artbrain.constants.Queries;
import com.artbrain.entity.Chapter;
import com.artbrain.mapper.Mapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChapterDAO {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  private Mapper mapper;

  public List<Chapter> findChaptersByCourseId(Long courseId) {
    return jdbcTemplate.query(Queries.LOAD_CHAPTERS_BY_COURSE_ID, mapper::mapChapter, courseId);
  }

  public Chapter findChapterById(Long id) {
    List<Chapter> chapters = jdbcTemplate.query(Queries.LOAD_CHAPTER_BY_ID, mapper::mapChapter, id);
    if (chapters == null || chapters.isEmpty()) {
      return null;
    }
    return chapters.get(0);
  }
}
