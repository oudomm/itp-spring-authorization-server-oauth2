package dev.oudom.authserver.features.publics;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // easiest: just show a "logged in" page that already exists under /public/**
        return "redirect:/public/success";
    }

    @GetMapping("/public/success")
    public String success() {
        // If you don't have a Thymeleaf template yet, we can make this return plain text instead.
        return "success";
    }
}
