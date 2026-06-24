package com.example.petmall.service;

import com.example.petmall.mapper.MerchantApplicationMapper;
import com.example.petmall.mapper.UserMapper;
import com.example.petmall.model.MerchantApplication;
import com.example.petmall.model.User;
import com.example.petmall.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService {
    private final UserMapper userMapper;
    private final MerchantApplicationMapper applicationMapper;

    public AuthService(UserMapper userMapper, MerchantApplicationMapper applicationMapper) {
        this.userMapper = userMapper;
        this.applicationMapper = applicationMapper;
    }

    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null || !"ACTIVE".equals(user.getStatus())) {
            return null;
        }
        return PasswordUtil.matches(password, user.getPasswordSalt(), user.getPasswordHash()) ? user : null;
    }

    @Transactional
    public String register(String username, String password, String displayName, String phone,
                           String role, String shopName, String reason) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password) || password.length() < 4) {
            return "用户名和密码不能为空，密码至少 4 位。";
        }
        if (userMapper.findByUsername(username) != null) {
            return "用户名已存在。";
        }
        boolean merchant = "MERCHANT".equals(role);
        User user = new User();
        user.setUsername(username.trim());
        String salt = PasswordUtil.newSalt();
        user.setPasswordSalt(salt);
        user.setPasswordHash(PasswordUtil.sha256(password, salt));
        user.setRole(merchant ? "MERCHANT" : "CUSTOMER");
        user.setDisplayName(StringUtils.hasText(displayName) ? displayName.trim() : username.trim());
        user.setPhone(phone);
        user.setStatus("ACTIVE");
        user.setMerchantReviewStatus(merchant ? "PENDING" : "NONE");
        userMapper.insert(user);

        if (merchant) {
            if (!StringUtils.hasText(shopName) || !StringUtils.hasText(reason)) {
                throw new IllegalArgumentException("商家注册必须填写店铺名称和申请说明。");
            }
            MerchantApplication application = new MerchantApplication();
            application.setUserId(user.getId());
            application.setShopName(shopName.trim());
            application.setReason(reason.trim());
            application.setStatus("PENDING");
            applicationMapper.insert(application);
        }
        return null;
    }
}
