package com.artbrain.controller;

import com.artbrain.dao.CommentDAO;
import com.artbrain.dao.CommunityPostDAO;
import com.artbrain.dao.UserDetailsServiceDAO;
import com.artbrain.entity.Comment;
import com.artbrain.entity.CommunityPost;
import com.artbrain.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/community")
public class CommunityController {

    @Autowired
    private CommunityPostDAO communityPostDAO;

    @Autowired
    private CommentDAO commentDAO;

    @Autowired
    private UserDetailsServiceDAO userDetailsServiceDAO;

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

    @GetMapping
    public String communityPage(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("isPaid", isUserPaid());
        
        List<CommunityPost> posts;
        if (keyword != null && !keyword.trim().isEmpty()) {
            posts = communityPostDAO.searchPosts(keyword);
            model.addAttribute("keyword", keyword);
        } else {
            posts = communityPostDAO.findAllPosts();
        }
        
        model.addAttribute("posts", posts);
        return "community";
    }

    @GetMapping("/post/{id}")
    public String postDetailPage(@PathVariable Long id, Model model) {
        model.addAttribute("isPaid", isUserPaid());
        
        CommunityPost post = communityPostDAO.findPostById(id);
        if (post == null) {
            return "redirect:/community";
        }
        
        communityPostDAO.incrementViewCount(id);
        post.setViewCount(post.getViewCount() + 1);
        
        List<Comment> comments = commentDAO.findCommentsByPostId(id);
        
        User author = null;
        try {
            author = userDetailsServiceDAO.loadUserEntityByUsername(post.getUsername());
        } catch (Exception e) {
            // ignore
        }
        
        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("author", author);
        model.addAttribute("currentUsername", getCurrentUsername());
        
        return "post-detail";
    }

    @GetMapping("/api/posts")
    public ResponseEntity<Map<String, Object>> getPosts(@RequestParam(value = "keyword", required = false) String keyword) {
        try {
            List<CommunityPost> posts;
            if (keyword != null && !keyword.trim().isEmpty()) {
                posts = communityPostDAO.searchPosts(keyword);
            } else {
                posts = communityPostDAO.findAllPosts();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("posts", posts);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取帖子列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/api/create")
    public ResponseEntity<Map<String, Object>> createPost(@RequestBody Map<String, String> request) {
        String username = getCurrentUsername();
        String title = request.get("title");
        String content = request.get("content");
        String sourceSessionId = request.get("sourceSessionId");
        
        if (title == null || title.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "标题不能为空");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        if (content == null || content.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "内容不能为空");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        try {
            Long postId = communityPostDAO.savePost(username, title, content, sourceSessionId);
            
            if (postId == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "创建帖子失败");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("postId", postId);
            response.put("message", "帖子创建成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "创建帖子失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/api/comment")
    public ResponseEntity<Map<String, Object>> addComment(@RequestBody Map<String, String> request) {
        String username = getCurrentUsername();
        String postIdStr = request.get("postId");
        String content = request.get("content");
        
        if (postIdStr == null || postIdStr.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "帖子ID不能为空");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        if (content == null || content.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "评论内容不能为空");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        try {
            Long postId = Long.parseLong(postIdStr);
            
            CommunityPost post = communityPostDAO.findPostById(postId);
            if (post == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "帖子不存在");
                return ResponseEntity.notFound().build();
            }
            
            Long commentId = commentDAO.saveComment(postId, username, content);
            communityPostDAO.incrementCommentCount(postId);
            
            if (commentId == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "添加评论失败");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("commentId", commentId);
            response.put("message", "评论添加成功");
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "无效的帖子ID");
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "添加评论失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/api/post/{id}")
    public ResponseEntity<Map<String, Object>> getPostDetail(@PathVariable Long id) {
        try {
            CommunityPost post = communityPostDAO.findPostById(id);
            if (post == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "帖子不存在");
                return ResponseEntity.notFound().build();
            }
            
            List<Comment> comments = commentDAO.findCommentsByPostId(id);
            
            User author = null;
            try {
                author = userDetailsServiceDAO.loadUserEntityByUsername(post.getUsername());
            } catch (Exception e) {
                // ignore
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("post", post);
            response.put("comments", comments);
            response.put("author", author);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取帖子详情失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
