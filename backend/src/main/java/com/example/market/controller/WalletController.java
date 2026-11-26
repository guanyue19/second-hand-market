package com.example.market.controller;

import com.example.market.common.Result;
import com.example.market.common.UserContext;
import com.example.market.entity.PointsLog;
import com.example.market.entity.User;
import com.example.market.entity.WalletTransaction;
import com.example.market.mapper.UserMapper;
import com.example.market.service.PointsService;
import com.example.market.service.WalletService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class WalletController {

    @Resource
    private WalletService walletService;

    @Resource
    private PointsService pointsService;

    @Resource
    private UserMapper userMapper;

    @GetMapping("/wallet")
    public Result<Map<String, Object>> wallet() {
        Long uid = UserContext.userId();
        User user = userMapper.selectById(uid);
        List<WalletTransaction> transactions = walletService.list(uid);
        Map<String, Object> data = new HashMap<>();
        data.put("balance", user.getBalance());
        data.put("transactions", transactions);
        return Result.ok(data);
    }

    @GetMapping("/points")
    public Result<Map<String, Object>> points() {
        Long uid = UserContext.userId();
        User user = userMapper.selectById(uid);
        List<PointsLog> logs = pointsService.list(uid);
        Map<String, Object> data = new HashMap<>();
        data.put("points", user.getPoints());
        data.put("logs", logs);
        return Result.ok(data);
    }
}
