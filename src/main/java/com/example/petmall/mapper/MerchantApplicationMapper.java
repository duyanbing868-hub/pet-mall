package com.example.petmall.mapper;

import com.example.petmall.model.MerchantApplication;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MerchantApplicationMapper {
    int insert(MerchantApplication application);

    MerchantApplication findById(@Param("id") Long id);

    List<MerchantApplication> listAll();

    List<MerchantApplication> listPending();

    int review(@Param("id") Long id, @Param("status") String status, @Param("adminComment") String adminComment);
}
