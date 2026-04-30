package com.artbrain.dao;

import com.artbrain.constants.Queries;
import com.artbrain.entity.Chapter;
import com.artbrain.entity.Course;
import com.artbrain.mapper.Mapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseDAO {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @Autowired
  private Mapper mapper;

  @Autowired
  private ChapterDAO chapterDAO;

  public List<Course> findAllCourses() {
    List<Course> courses = jdbcTemplate.query(Queries.LOAD_ALL_COURSES, mapper::mapCourse);
    for (Course course : courses) {
      List<Chapter> chapters = chapterDAO.findChaptersByCourseId(course.getId());
      course.setChapters(chapters);
    }
    return courses;
  }

  public Course findCourseById(Long id) {
    List<Course> courses = jdbcTemplate.query(Queries.LOAD_COURSE_BY_ID, mapper::mapCourse, id);
    if (courses == null || courses.isEmpty()) {
      return null;
    }
    Course course = courses.get(0);
    List<Chapter> chapters = chapterDAO.findChaptersByCourseId(course.getId());
    course.setChapters(chapters);
    return course;
  }
}
