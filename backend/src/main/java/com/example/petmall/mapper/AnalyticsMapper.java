package com.example.petmall.mapper;

import com.example.petmall.model.AnalyticsMetric;
import com.example.petmall.model.BehaviorEventView;
import com.example.petmall.model.UserProfile;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AnalyticsMapper {
    int insertEvent(@Param("customerId") Long customerId,
                    @Param("eventType") String eventType,
                    @Param("productId") Long productId,
                    @Param("category") String category,
                    @Param("source") String source,
                    @Param("quantity") Integer quantity);

    int upsertProfile(@Param("customerId") Long customerId,
                      @Param("favoriteCategory") String favoriteCategory,
                      @Param("browseDelta") Integer browseDelta,
                      @Param("cartDelta") Integer cartDelta,
                      @Param("orderDelta") Integer orderDelta,
                      @Param("scoreDelta") Integer scoreDelta);

    String findFavoriteCategory(@Param("customerId") Long customerId);

    List<AnalyticsMetric> countEventsByType();

    List<AnalyticsMetric> countEventsByCategory();

    List<AnalyticsMetric> topProductsByEvent(@Param("eventType") String eventType);

    List<AnalyticsMetric> revenueByCategory();

    List<AnalyticsMetric> salesTrend(@Param("days") Integer days);

    List<AnalyticsMetric> userSegments();

    List<AnalyticsMetric> conversionFunnel();

    Integer countTodayEvents();

    List<BehaviorEventView> recentEvents(@Param("limit") Integer limit);

    List<UserProfile> listProfiles();
}
