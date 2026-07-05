package com.example.petmall.controller;

import com.example.petmall.model.User;
import com.example.petmall.util.WebUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {
    @ModelAttribute("loginUser")
    public User loginUser(HttpSession session) {
        return WebUtil.currentUser(session);
    }
}
