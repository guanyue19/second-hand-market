package com.example.market.controller;

import com.example.market.common.Result;
import com.example.market.common.UserContext;
import com.example.market.dto.OrderCreateDTO;
import com.example.market.dto.RefundDTO;
import com.example.market.dto.ReviewDTO;
import com.example.market.service.OrderService;
import com.example.market.service.ReviewService;
import com.example.market.vo.OrderVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {

    @Resource
    private OrderService orderService;

    @Resource
    private ReviewService reviewService;

    @PostMapping("/orders")
    public Result<List<Long>> create(@Validated @RequestBody OrderCreateDTO dto) {
        return Result.ok(orderService.create(UserContext.userId(), dto));
    }

    @PostMapping("/orders/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        orderService.confirm(UserContext.userId(), id);
        return Result.ok();
    }

    @PostMapping("/orders/{id}/refund")
    public Result<Void> refund(@PathVariable Long id, @RequestBody(required = false) RefundDTO dto) {
        orderService.applyRefund(UserContext.userId(), id, dto == null ? null : dto.getReason());
        return Result.ok();
    }

    @PostMapping("/orders/{id}/refund-audit")
    public Result<Void> refundAudit(@PathVariable Long id, @RequestParam boolean approved) {
        orderService.auditRefund(UserContext.userId(), id, approved);
        return Result.ok();
    }

    @PostMapping("/orders/{id}/review")
    public Result<Void> reviewProduct(@PathVariable Long id, @Validated @RequestBody ReviewDTO dto) {
        reviewService.reviewProduct(UserContext.userId(), id, dto);
        return Result.ok();
    }

    @PostMapping("/merchants/{id}/review")
    public Result<Void> reviewMerchant(@PathVariable Long id, @Validated @RequestBody ReviewDTO dto) {
        reviewService.reviewMerchant(UserContext.userId(), id, dto);
        return Result.ok();
    }

    @GetMapping("/orders/my")
    public Result<List<OrderVO>> myOrders() {
        return Result.ok(orderService.listMy(UserContext.userId()));
    }
}
