package com.example.petmall.mapper;

import com.example.petmall.model.AiConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AiConfigMapper {
    AiConfig findByKey(@Param("configKey") String configKey);

    List<AiConfig> listAll();

    int upsert(@Param("configKey") String configKey, @Param("configValue") String configValue);
}
