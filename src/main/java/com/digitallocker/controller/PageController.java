package com.digitallocker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page Controller - Serves static HTML pages.
 * Routes browser requests to the appropriate HTML pages.
 */
@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "redirect:/index.html";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "redirect:/dashboard.html";
    }

    @GetMapping("/admin")
    public String admin() {
        return "redirect:/admin.html";
    }
}
