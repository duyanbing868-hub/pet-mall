package com.example.petmall.model;

import java.time.LocalDateTime;

public class User {
    private Long id;
    private String username;
    private String passwordHash;
    private String passwordSalt;
    private String role;
    private String displayName;
    private String phone;
    private String status;
    private String merchantReviewStatus;
    private LocalDateTime createdAt;

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isCustomer() {
        return "CUSTOMER".equals(role);
    }

    public boolean isMerchant() {
        return "MERCHANT".equals(role);
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public boolean isMerchantApproved() {
        return isMerchant() && "APPROVED".equals(merchantReviewStatus);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPasswordSalt() { return passwordSalt; }
    public void setPasswordSalt(String passwordSalt) { this.passwordSalt = passwordSalt; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMerchantReviewStatus() { return merchantReviewStatus; }
    public void setMerchantReviewStatus(String merchantReviewStatus) { this.merchantReviewStatus = merchantReviewStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}