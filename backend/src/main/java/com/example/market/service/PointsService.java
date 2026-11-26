package com.example.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.market.common.BizException;
import com.example.market.entity.PointsLog;
import com.example.market.entity.User;
import com.example.market.mapper.PointsLogMapper;
import com.example.market.mapper.UserMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

@Service
public class PointsService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private PointsLogMapper pointsLogMapper;

    public void earn(Long userId, int points, String reason) {
        User user = userMapper.selectById(userId);
        user.setPoints(user.getPoints() + points);
        userMapper.updateById(user);
        addLog(userId, points, reason);
    }

    public void deduct(Long userId, int points, String reason) {
        User user = userMapper.selectById(userId);
        if (user.getPoints() < points) {
            throw new BizException("积分不足");
        }
        user.setPoints(user.getPoints() - points);
        userMapper.updateById(user);
        addLog(userId, -points, reason);
    }

    public List<PointsLog> list(Long userId) {
        return pointsLogMapper.selectList(new LambdaQueryWrapper<PointsLog>()
                .eq(PointsLog::getUserId, userId)
                .orderByDesc(PointsLog::getId));
    }

    private void addLog(Long userId, int change, String reason) {
        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setChangeValue(change);
        log.setReason(reason);
        pointsLogMapper.insert(log);
    }
}
