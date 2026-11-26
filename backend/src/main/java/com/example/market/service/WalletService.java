package com.example.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.market.common.BizException;
import com.example.market.entity.Order;
import com.example.market.entity.User;
import com.example.market.entity.WalletTransaction;
import com.example.market.enums.FeeRate;
import com.example.market.enums.WalletStatus;
import com.example.market.enums.WalletType;
import com.example.market.mapper.UserMapper;
import com.example.market.mapper.WalletTransactionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class WalletService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private WalletTransactionMapper walletTransactionMapper;

    public void freeze(Long userId, BigDecimal amount, Long orderId) {
        User user = userMapper.selectById(userId);
        if (user.getBalance().compareTo(amount) < 0) {
            throw new BizException("钱包余额不足，请先充值");
        }
        user.setBalance(user.getBalance().subtract(amount));
        userMapper.updateById(user);
        addFlow(userId, orderId, WalletType.FREEZE, amount.negate(),
                WalletStatus.FROZEN, user.getBalance(), "购买商品，金额进入平台中间账户");
    }

    @Transactional(rollbackFor = Exception.class)
    public void settle(Order order) {
        BigDecimal amount = order.getTotalAmount();
        User merchant = userMapper.selectById(order.getMerchantId());
        BigDecimal rate = FeeRate.of(merchant.getMerchantLevel());
        BigDecimal fee = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal income = amount.subtract(fee);

        merchant.setBalance(merchant.getBalance().add(income));
        userMapper.updateById(merchant);

        addFlow(merchant.getId(), order.getId(), WalletType.INCOME, income,
                WalletStatus.AVAILABLE, merchant.getBalance(),
                "货款收入（已扣除平台" + rate + "手续费）");
        addFlow(merchant.getId(), order.getId(), WalletType.FEE, fee.negate(),
                WalletStatus.AVAILABLE, merchant.getBalance(), "平台交易手续费");
    }

    public void recharge(Long userId, BigDecimal amount) {
        User user = userMapper.selectById(userId);
        user.setBalance(user.getBalance().add(amount));
        userMapper.updateById(user);
        addFlow(userId, null, WalletType.RECHARGE, amount,
                WalletStatus.AVAILABLE, user.getBalance(), "管理员充值");
    }

    public void refund(Long userId, BigDecimal amount, Long orderId) {
        User user = userMapper.selectById(userId);
        user.setBalance(user.getBalance().add(amount));
        userMapper.updateById(user);
        addFlow(userId, orderId, WalletType.REFUND, amount,
                WalletStatus.AVAILABLE, user.getBalance(), "退货退款");
    }

    public List<WalletTransaction> list(Long userId) {
        return walletTransactionMapper.selectList(new LambdaQueryWrapper<WalletTransaction>()
                .eq(WalletTransaction::getUserId, userId)
                .orderByDesc(WalletTransaction::getId));
    }

    private void addFlow(Long userId, Long orderId, WalletType type, BigDecimal amount,
                         WalletStatus status, BigDecimal balanceAfter, String remark) {
        WalletTransaction t = new WalletTransaction();
        t.setUserId(userId);
        t.setOrderId(orderId);
        t.setType(type.getCode());
        t.setAmount(amount);
        t.setStatus(status.getCode());
        t.setBalanceAfter(balanceAfter);
        t.setRemark(remark);
        walletTransactionMapper.insert(t);
    }
}
