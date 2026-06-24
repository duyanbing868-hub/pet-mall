package com.example.petmall.mapper;

import com.example.petmall.model.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {
    User findById(@Param("id") Long id);

    User findByUsername(@Param("username") String username);

    List<User> listManageableUsers();

    int insert(User user);

    int updateStatus(@Param("id") Long id, @Param("role") String role, @Param("status") String status);

    int updateMerchantReviewStatus(@Param("id") Long id, @Param("reviewStatus") String reviewStatus);
}
