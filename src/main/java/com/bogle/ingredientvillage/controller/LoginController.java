package com.bogle.ingredientvillage.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {
    @GetMapping("/login")
    public String login() {
        return "index"; // templates/login.html 파일 경로(뷰 이름)를 반환해야 함
    }
    }


