package com.bogle.ingredientvillage.controller;

import com.bogle.ingredientvillage.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequiredArgsConstructor
public class JoinController {
    private final UserService userService;

    @GetMapping("/join")
    public String joinPage() {
        return "join"; // templates/join.html
    }

    @PostMapping("/join")
    public String join(@RequestParam String username, @RequestParam String password) {
        try {
            userService.register(username, password);
        } catch (IllegalStateException e) {
            return "redirect:/join?error=true";
        }
        return "redirect:/login?joined=true";
    }
}