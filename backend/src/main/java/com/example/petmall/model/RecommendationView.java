package com.example.petmall.model;

import java.math.BigDecimal;

public class RecommendationView extends Product {
    private BigDecimal recommendScore;
    private String recommendReason;
    private String strategyName;

    public BigDecimal getRecommendScore() { return recommendScore; }
    public void setRecommendScore(BigDecimal recommendScore) { this.recommendScore = recommendScore; }
    public String getRecommendReason() { return recommendReason; }
    public void setRecommendReason(String recommendReason) { this.recommendReason = recommendReason; }
    public String getStrategyName() { return strategyName; }
    public void setStrategyName(String strategyName) { this.strategyName = strategyName; }
}
