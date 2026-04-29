package com.artbrain.controller;

import com.artbrain.dao.ChatHistoryDAO;
import com.artbrain.dao.UserDetailsServiceDAO;
import com.artbrain.dto.StudentInfo;
import com.artbrain.entity.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.SessionAttributes;

@Controller
@SessionAttributes("studentInfo")
public class UserController {

  @Autowired
  private UserDetailsServiceDAO userDetailsServiceDAO;

  @Autowired
  private ChatHistoryDAO chatHistoryDAO;

  private String getCurrentUsername() {
    Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    if (principal instanceof UserDetails) {
      return ((UserDetails) principal).getUsername();
    } else {
      return principal.toString();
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

  @RequestMapping(value = "/profile", method = RequestMethod.GET)
  public String profilePage(Model model) {
    String username = getCurrentUsername();
    int chatCount = 0;
    try {
      chatCount = chatHistoryDAO.countUserMessages(username);
    } catch (Exception e) {
      chatCount = 0;
    }
    model.addAttribute("chatCount", chatCount);
    return "profile";
  }

  @RequestMapping(value = "/chat-history", method = RequestMethod.GET)
  public String chatHistoryPage() {
    return "chat-history";
  }

  @RequestMapping(value = "/buy-course", method = RequestMethod.GET)
  public String buyCoursePage(Model model) {
    model.addAttribute("studentInfo", new StudentInfo());
    return "buy-course";
  }

  @RequestMapping(value = "/buy-course", method = RequestMethod.POST)
  public String submitStudentInfo(@ModelAttribute StudentInfo studentInfo, Model model) {
    model.addAttribute("studentInfo", studentInfo);
    return "redirect:/payment";
  }

  @RequestMapping(value = "/payment", method = RequestMethod.GET)
  public String paymentPage(@ModelAttribute StudentInfo studentInfo, Model model) {
    model.addAttribute("studentInfo", studentInfo);
    return "payment";
  }
}
