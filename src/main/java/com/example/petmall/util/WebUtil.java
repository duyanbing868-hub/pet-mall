package com.example.petmall.util;

import com.example.petmall.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;

public final class WebUtil {
    private WebUtil() {
    }

    public static User currentUser(HttpSession session) {
        Object user = session.getAttribute("loginUser");
        return user instanceof User ? (User) user : null;
    }

    public static boolean requireRole(User user, String role, Model model) {
        if (user == null) {
            model.addAttribute("message", "请先登录。");
            return false;
        }
        if (!user.isActive()) {
            model.addAttribute("message", "账号已被禁用，请联系管理员。");
            return false;
        }
        if (!role.equals(user.getRole())) {
            model.addAttribute("message", "当前账号没有访问该功能的权限。");
            return false;
        }
        return true;
    }
}
