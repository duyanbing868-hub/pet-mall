package com.example.petmall.controller;

import com.example.petmall.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {
    private final ProductService productService;

    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping({"/", "/products"})
    public String index(@RequestParam(required = false) String category,
                        @RequestParam(required = false) String keyword,
                        Model model) {
        model.addAttribute("products", productService.listOnSale(category, keyword));
        model.addAttribute("category", category);
        model.addAttribute("keyword", keyword);
        return "index";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        return "product-detail";
    }
}