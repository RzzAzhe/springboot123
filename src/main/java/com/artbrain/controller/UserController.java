package com.artbrain.controller;

import com.artbrain.dao.ChapterDAO;
import com.artbrain.dao.ChatHistoryDAO;
import com.artbrain.dao.CourseDAO;
import com.artbrain.dao.UserDetailsServiceDAO;
import com.artbrain.dto.StudentInfo;
import com.artbrain.entity.Chapter;
import com.artbrain.entity.Course;
import com.artbrain.entity.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.SessionAttributes;

import java.util.List;

@Controller
@SessionAttributes("studentInfo")
public class UserController {

  @Autowired
  private UserDetailsServiceDAO userDetailsServiceDAO;

  @Autowired
  private ChatHistoryDAO chatHistoryDAO;

  @Autowired
  private CourseDAO courseDAO;

  @Autowired
  private ChapterDAO chapterDAO;

  private String getCurrentUsername() {
    Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    if (principal instanceof UserDetails) {
      return ((UserDetails) principal).getUsername();
    } else {
      return principal.toString();
    }
  }

  private boolean isUserPaid() {
    try {
      String username = getCurrentUsername();
      User user = userDetailsServiceDAO.loadUserEntityByUsername(username);
      return user != null && user.isPaid();
    } catch (Exception e) {
      return false;
    }
  }

  @PreAuthorize("isAnonymous()")
  @RequestMapping(value = "/registration", method = RequestMethod.POST)
  public String registration(User newUser) {
    try {
      if (userDetailsServiceDAO.loadUserEntityByUsername(newUser.getUsername()) != null) {
        return "redirect:" + "/login?registration&error";
      } else {
        userDetailsServiceDAO.saveUser(newUser);
        return "redirect:" + "/login?registration&success";
      }
    } catch (Exception e) {
      e.printStackTrace();
      return "redirect:" + "/login?registration&errorServer";
    }
  }

  @PreAuthorize("isAnonymous()")
  @RequestMapping(value = "/login", method = RequestMethod.GET)
  public String loginPage() {
    return "login";
  }

  @RequestMapping(value = "/", method = RequestMethod.GET)
  public String homePage(Model model) {
    model.addAttribute("isPaid", isUserPaid());
    return "home";
  }

  @RequestMapping(value = "/profile", method = RequestMethod.GET)
  public String profilePage(Model model) {
    String username = getCurrentUsername();
    int chatCount = 0;
    boolean isPaid = isUserPaid();
    try {
      chatCount = chatHistoryDAO.countUserMessages(username);
    } catch (Exception e) {
      chatCount = 0;
    }
    model.addAttribute("chatCount", chatCount);
    model.addAttribute("isPaid", isPaid);
    return "profile";
  }

  @RequestMapping(value = "/chat-history", method = RequestMethod.GET)
  public String chatHistoryPage(Model model) {
    model.addAttribute("isPaid", isUserPaid());
    return "chat-history";
  }

  @RequestMapping(value = "/buy-course", method = RequestMethod.GET)
  public String buyCoursePage(Model model) {
    model.addAttribute("studentInfo", new StudentInfo());
    model.addAttribute("isPaid", isUserPaid());
    if (isUserPaid()) {
      return "redirect:/my-courses";
    }
    return "buy-course";
  }

  @RequestMapping(value = "/buy-course", method = RequestMethod.POST)
  public String submitStudentInfo(@ModelAttribute StudentInfo studentInfo, Model model) {
    model.addAttribute("studentInfo", studentInfo);
    model.addAttribute("isPaid", isUserPaid());
    return "redirect:/payment";
  }

  @RequestMapping(value = "/payment", method = RequestMethod.GET)
  public String paymentPage(@ModelAttribute StudentInfo studentInfo, Model model) {
    model.addAttribute("studentInfo", studentInfo);
    model.addAttribute("isPaid", isUserPaid());
    return "payment";
  }

  @RequestMapping(value = "/payment-success", method = RequestMethod.POST)
  public String paymentSuccess() {
    try {
      String username = getCurrentUsername();
      userDetailsServiceDAO.updateUserPaidStatus(username, true);
    } catch (Exception e) {
      e.printStackTrace();
    }
    return "redirect:/my-courses";
  }

  @RequestMapping(value = "/my-courses", method = RequestMethod.GET)
  public String myCoursesPage(Model model) {
    boolean isPaid = isUserPaid();
    model.addAttribute("isPaid", isPaid);
    if (!isPaid) {
      return "redirect:/buy-course";
    }
    List<Course> courses = courseDAO.findAllCourses();
    model.addAttribute("courses", courses);
    return "my-courses";
  }

  @GetMapping("/course-detail/{chapterId}")
  public String courseDetailPage(@PathVariable Long chapterId, Model model) {
    boolean isPaid = isUserPaid();
    model.addAttribute("isPaid", isPaid);
    if (!isPaid) {
      return "redirect:/buy-course";
    }
    Chapter chapter = chapterDAO.findChapterById(chapterId);
    Course course = null;
    if (chapter != null) {
      course = courseDAO.findCourseById(chapter.getCourseId());
    }
    model.addAttribute("chapter", chapter);
    model.addAttribute("course", course);
    return "course-detail";
  }
}
