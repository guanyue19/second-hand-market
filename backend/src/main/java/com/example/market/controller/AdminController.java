package com.example.market.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.market.common.Result;
import com.example.market.common.annotation.RequireAdmin;
import com.example.market.dto.AuditDTO;
import com.example.market.dto.LevelDTO;
import com.example.market.dto.RechargeDTO;
import com.example.market.entity.Product;
import com.example.market.entity.User;
import com.example.market.service.ProductService;
import com.example.market.service.UserService;
import com.example.market.service.WalletService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/admin")
@RequireAdmin
public class AdminController {

    @Resource
    private UserService userService;

    @Resource
    private ProductService productService;

    @Resource
    private WalletService walletService;

    @GetMapping("/users")
    public Result<Page<User>> users(@RequestParam(defaultValue = "1") long page,
                                    @RequestParam(defaultValue = "10") long size,
                                    @RequestParam(required = false) String keyword) {
        return Result.ok(userService.listUsers(page, size, keyword));
    }

    @PutMapping("/users/{id}/audit")
    public Result<Void> auditUser(@PathVariable Long id, @Validated @RequestBody AuditDTO dto) {
        userService.audit(id, dto.getApproved());
        return Result.ok();
    }

    @PutMapping("/users/{id}/recharge")
    public Result<Void> recharge(@PathVariable Long id, @Validated @RequestBody RechargeDTO dto) {
        walletService.recharge(id, dto.getAmount());
        return Result.ok();
    }

    @PutMapping("/users/{id}/level")
    public Result<Void> level(@PathVariable Long id, @Validated @RequestBody LevelDTO dto) {
        userService.setLevel(id, dto.getLevel());
        return Result.ok();
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return Result.ok();
    }

    @GetMapping("/products")
    public Result<Page<Product>> products(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(productService.listPending(page, size));
    }

    @PutMapping("/products/{id}/audit")
    public Result<Void> auditProduct(@PathVariable Long id, @Validated @RequestBody AuditDTO dto) {
        productService.audit(id, dto.getApproved());
        return Result.ok();
    }
}
