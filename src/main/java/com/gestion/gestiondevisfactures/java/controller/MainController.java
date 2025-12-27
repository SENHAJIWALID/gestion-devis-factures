package com.gestion.gestiondevisfactures.java.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String index() {
        return "index.html";  // Just return the filename, NO "forward:"
    }

    @GetMapping("/login")
    public String login() {
        return "login.html";  // Just return the filename
    }

    // REMOVE ALL OTHER METHODS!
    // Spring Boot automatically serves static files from /static folder
    // DO NOT add methods for clients.html, produits.html, etc.
}