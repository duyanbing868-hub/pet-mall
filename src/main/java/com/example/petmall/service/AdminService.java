package com.example.petmall.service;

import com.example.petmall.mapper.MerchantApplicationMapper;
import com.example.petmall.mapper.UserMapper;
import com.example.petmall.model.MerchantApplication;
import com.example.petmall.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {
    private final UserMapper userMapper;
    private final MerchantApplicationMapper applicationMapper;

    public AdminService(UserMapper userMapper, MerchantApplicationMapper applicationMapper) {
        this.userMapper = userMapper;
        this.applicationMapper = applicationMapper;
    }

    public List<User> listAccounts() {
        return userMapper.listManageableUsers();
    }

    public List<MerchantApplication> listApplications() {
        return applicationMapper.listAll();
    }

    public void updateAccountStatus(Long id, String role, String status) {
        userMapper.updateStatus(id, role, status);
    }

    @Transactional
    public void reviewMerchantApplication(Long applicationId, String status, String comment) {
        MerchantApplication application = applicationMapper.findById(applicationId);
        if (application == null) {
            return;
        }
        int updated = applicationMapper.review(applicationId, status, comment);
        if (updated == 1) {
            userMapper.updateMerchantReviewStatus(application.getUserId(), status);
        }
    }
}
