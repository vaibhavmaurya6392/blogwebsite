package com.student.blog.controller;
import com.student.blog.model.*; import com.student.blog.repo.*; import com.student.blog.service.UserContext; import java.util.*; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/blogs") @CrossOrigin(origins="*")
public class BlogController {
 private final BlogPostRepository postRepo; private final BlogCommentRepository commentRepo; private final UserContext userContext;
 public BlogController(BlogPostRepository postRepo, BlogCommentRepository commentRepo, UserContext userContext) { this.postRepo=postRepo; this.commentRepo=commentRepo; this.userContext=userContext; }
 @GetMapping public List<BlogPost> posts() { return postRepo.findAllByOrderByCreatedAtDesc(); }
 @PostMapping public BlogPost create(@RequestHeader("X-Auth-Token") String token, @RequestBody BlogPost post) { post.setAuthor(userContext.requireUser(token)); post.setSource(post.getSource()==null?"Community":post.getSource()); return postRepo.save(post); }
 @PostMapping("/<built-in function id>/like") public BlogPost like(@PathVariable Long id) { BlogPost p=postRepo.findById(id).orElseThrow(); p.setLikesCount(p.getLikesCount()+1); return postRepo.save(p); }
 @GetMapping("/<built-in function id>/comments") public List<BlogComment> comments(@PathVariable Long id) { return commentRepo.findByPostIdOrderByCreatedAtAsc(id); }
 @PostMapping("/<built-in function id>/comments") public BlogComment comment(@RequestHeader("X-Auth-Token") String token, @PathVariable Long id, @RequestBody Map<String,String> body) { BlogComment c=new BlogComment(); c.setPost(postRepo.findById(id).orElseThrow()); c.setAuthor(userContext.requireUser(token)); c.setBody(body.get("body")); return commentRepo.save(c); }
 @GetMapping("/public/external") public List<Map<String,String>> external() { return List.of(Map.of("title","AI UX patterns worth borrowing","source","Dev Community","summary","A design inspiration article for product builders.","url","https://dev.to"),Map.of("title","How to keep users coming back","source","Product School","summary","Retention-focused writing and feature ideas.","url","https://productschool.com")); }
 }
