package com.kayple.chat.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/chat";
    }
    
    @GetMapping("/error")
    public String error() {
        return "error";
    }
}
