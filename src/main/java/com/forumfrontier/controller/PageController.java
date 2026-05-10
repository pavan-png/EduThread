package com.forumfrontier.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String index() { return "index"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String register() { return "register"; }

    @GetMapping("/forum")
    public String forum() { return "forum"; }

    @GetMapping("/forum/thread/{id}")
    public String thread() { return "thread"; }

    @GetMapping("/forum/new-thread")
    public String newThread() { return "new-thread"; }

    @GetMapping("/resources")
    public String resources() { return "resources"; }

    @GetMapping("/chat")
    public String chat() { return "chat"; }

    @GetMapping("/profile")
    public String profile() { return "profile"; }

    @GetMapping("/leaderboard")
    public String leaderboard() { return "leaderboard"; }

    @GetMapping("/admin")
    public String admin() { return "admin"; }

    // Redirect admin sub-routes to the single-page admin dashboard
    @GetMapping("/admin/users")
    public String adminUsers() { return "redirect:/admin"; }

    @GetMapping("/admin/categories")
    public String adminCategories() { return "redirect:/admin"; }
}
