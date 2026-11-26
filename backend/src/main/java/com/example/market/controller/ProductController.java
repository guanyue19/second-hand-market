package com.example.market.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.market.common.Result;
import com.example.market.common.UserContext;
import com.example.market.dto.ProductDTO;
import com.example.market.entity.Product;
import com.example.market.service.ProductService;
import com.example.market.vo.ProductDetailVO;
import com.example.market.vo.ProductVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {

    @Resource
    private ProductService productService;

    @GetMapping("/products")
    public Result<IPage<ProductVO>> search(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Long categoryId,
                                           @RequestParam(defaultValue = "rating") String sortBy,
                                           @RequestParam(defaultValue = "desc") String order) {
        return Result.ok(productService.search(page, size, keyword, categoryId, sortBy, order));
    }

    @GetMapping("/products/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Long id) {
        return Result.ok(productService.detail(id));
    }

    @PostMapping("/products")
    public Result<Void> publish(@Validated @RequestBody ProductDTO dto) {
        productService.publish(dto);
        return Result.ok();
    }

    @PutMapping("/products/{id}/off")
    public Result<Void> off(@PathVariable Long id) {
        productService.off(id);
        return Result.ok();
    }

    @GetMapping("/shops/{merchantId}/products")
    public Result<List<ProductVO>> shopProducts(@PathVariable Long merchantId) {
        return Result.ok(productService.listShopProducts(merchantId));
    }

    @GetMapping("/merchant/products")
    public Result<List<Product>> myProducts() {
        return Result.ok(productService.listMyProducts(UserContext.userId()));
    }
}
