package com.example.petmall.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class UserProfile {
    private Long customerId;
    private String customerName;
    private String favoriteCategory;
    private Integer browseCount;
    private Integer cartCount;
    private Integer orderCount;
    private Integer activityScore;
    private BigDecimal totalAmount;
    private Integer recencyDays;
    private String segmentName;
    private String spendingLevel;
    private String activityLevel;
    private String consumptionFrequency;
    private String timePreference;
    private Integer activeHour;
    private Integer activeTimeCount;
    private String rfmCluster;
    private Integer rScore;
    private Integer fScore;
    private Integer mScore;
    private String profileTags;
    private LocalDateTime lastActiveAt;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getFavoriteCategory() { return favoriteCategory; }
    public void setFavoriteCategory(String favoriteCategory) { this.favoriteCategory = favoriteCategory; }
    public Integer getBrowseCount() { return browseCount; }
    public void setBrowseCount(Integer browseCount) { this.browseCount = browseCount; }
    public Integer getCartCount() { return cartCount; }
    public void setCartCount(Integer cartCount) { this.cartCount = cartCount; }
    public Integer getOrderCount() { return orderCount; }
    public void setOrderCount(Integer orderCount) { this.orderCount = orderCount; }
    public Integer getActivityScore() { return activityScore; }
    public void setActivityScore(Integer activityScore) { this.activityScore = activityScore; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public Integer getRecencyDays() { return recencyDays; }
    public void setRecencyDays(Integer recencyDays) { this.recencyDays = recencyDays; }
    public String getSegmentName() { return segmentName; }
    public void setSegmentName(String segmentName) { this.segmentName = segmentName; }
    public String getSpendingLevel() { return spendingLevel; }
    public void setSpendingLevel(String spendingLevel) { this.spendingLevel = spendingLevel; }
    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String activityLevel) { this.activityLevel = activityLevel; }
    public String getConsumptionFrequency() { return consumptionFrequency; }
    public void setConsumptionFrequency(String consumptionFrequency) { this.consumptionFrequency = consumptionFrequency; }
    public String getTimePreference() { return timePreference; }
    public void setTimePreference(String timePreference) { this.timePreference = timePreference; }
    public Integer getActiveHour() { return activeHour; }
    public void setActiveHour(Integer activeHour) { this.activeHour = activeHour; }
    public Integer getActiveTimeCount() { return activeTimeCount; }
    public void setActiveTimeCount(Integer activeTimeCount) { this.activeTimeCount = activeTimeCount; }
    public String getRfmCluster() { return rfmCluster; }
    public void setRfmCluster(String rfmCluster) { this.rfmCluster = rfmCluster; }
    public Integer getRScore() { return rScore; }
    public void setRScore(Integer rScore) { this.rScore = rScore; }
    public Integer getFScore() { return fScore; }
    public void setFScore(Integer fScore) { this.fScore = fScore; }
    public Integer getMScore() { return mScore; }
    public void setMScore(Integer mScore) { this.mScore = mScore; }
    public String getProfileTags() { return profileTags; }
    public void setProfileTags(String profileTags) { this.profileTags = profileTags; }
    public LocalDateTime getLastActiveAt() { return lastActiveAt; }
    public void setLastActiveAt(LocalDateTime lastActiveAt) { this.lastActiveAt = lastActiveAt; }
}
