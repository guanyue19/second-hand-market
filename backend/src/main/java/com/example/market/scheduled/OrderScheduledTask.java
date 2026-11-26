package com.example.market.scheduled;

import com.example.market.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

@Slf4j
@Component
public class OrderScheduledTask {

    @Resource
    private OrderService orderService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void autoConfirmTimeoutOrders() {
        log.info("定时任务：开始处理 7 天未确认收货订单");
        orderService.autoConfirmTimeoutOrders();
    }
}
