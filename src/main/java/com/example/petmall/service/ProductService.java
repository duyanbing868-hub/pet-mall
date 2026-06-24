package com.example.petmall.service;

import com.example.petmall.mapper.ProductMapper;
import com.example.petmall.model.Product;
import com.example.petmall.model.User;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public List<Product> listOnSale(String category, String keyword) {
        return productMapper.listOnSale(emptyToNull(category), emptyToNull(keyword));
    }

    public Product findById(Long id) {
        return productMapper.findById(id);
    }

    public List<Product> listByMerchant(Long merchantId) {
        return productMapper.listByMerchant(merchantId);
    }

    public List<Product> listAllForAdmin() {
        return productMapper.listAllForAdmin();
    }

    public String createProduct(User merchant, Product product) {
        if (merchant == null || !merchant.isMerchant()) {
            return "只有商家账号可以上架商品。";
        }
        if (!merchant.isMerchantApproved()) {
            return "商家申请尚未通过管理员审核，暂不能上架商品。";
        }
        String error = validateProduct(product);
        if (error != null) {
            return error;
        }
        product.setMerchantId(merchant.getId());
        productMapper.insert(product);
        return null;
    }

    public String updateByMerchant(User merchant, Product product) {
        Product current = productMapper.findById(product.getId());
        if (current == null || !current.getMerchantId().equals(merchant.getId())) {
            return "只能管理自己上架的商品。";
        }
        if ("RETURNED".equals(current.getStatus())) {
            return "商品已被管理员打回，不能直接修改后恢复，请联系管理员重新确认。";
        }
        String error = validateProduct(product);
        if (error != null) {
            return error;
        }
        product.setMerchantId(merchant.getId());
        productMapper.updateByMerchant(product);
        return null;
    }

    public String setMerchantStatus(User merchant, Long productId, String status) {
        if (!"ON_SALE".equals(status) && !"OFF_SALE".equals(status)) {
            return "商品状态不合法。";
        }
        Product current = productMapper.findById(productId);
        if (current == null || !current.getMerchantId().equals(merchant.getId())) {
            return "只能管理自己上架的商品。";
        }
        if ("RETURNED".equals(current.getStatus())) {
            return "管理员已打回该商品，不能直接重新上架。";
        }
        productMapper.updateMerchantStatus(productId, merchant.getId(), status);
        return null;
    }

    public void returnProduct(Long id, String reason) {
        productMapper.updateStatus(id, "RETURNED", StringUtils.hasText(reason) ? reason : "管理员打回商品，请商家修改后重新处理。");
    }

    private String validateProduct(Product product) {
        if (!StringUtils.hasText(product.getName()) || !StringUtils.hasText(product.getCategory())) {
            return "商品名称和分类不能为空。";
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return "商品价格必须大于 0。";
        }
        if (product.getStock() == null || product.getStock() < 1) {
            return "商品库存必须大于 0。";
        }
        if (!StringUtils.hasText(product.getImageUrl())) {
            product.setImageUrl("/images/pet-default.svg");
        }
        return null;
    }

    private String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
