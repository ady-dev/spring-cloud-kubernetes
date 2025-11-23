package com.adycode.discovery.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home Controller
 * Redirects root URL to dashboard
 */
@Controller
public class HomeController {
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}
