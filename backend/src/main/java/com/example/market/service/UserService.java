package com.example.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.market.common.BizException;
import com.example.market.entity.User;
import com.example.market.enums.UserStatus;
import com.example.market.mapper.UserMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    public Page<User> listUsers(long page, long size, String keyword) {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getId);
        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.and(w -> w.like(User::getUsername, keyword).or().like(User::getName, keyword));
        }
        return userMapper.selectPage(new Page<>(page, size), qw);
    }

    public void audit(Long id, boolean approved) {
        User user = getById(id);
        user.setStatus(approved ? UserStatus.NORMAL.getCode() : UserStatus.PENDING.getCode());
        userMapper.updateById(user);
    }

    public void setLevel(Long id, int level) {
        User user = getById(id);
        user.setMerchantLevel(level);
        userMapper.updateById(user);
    }

    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }
}
