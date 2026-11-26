package com.example.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.market.common.BizException;
import com.example.market.common.JwtUtil;
import com.example.market.dto.LoginDTO;
import com.example.market.dto.RegisterDTO;
import com.example.market.entity.User;
import com.example.market.enums.Role;
import com.example.market.enums.UserStatus;
import com.example.market.mapper.UserMapper;
import com.example.market.util.CaptchaUtil;
import com.example.market.vo.LoginVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;

@Service
public class AuthService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Resource
    private UserMapper userMapper;

    @Resource
    private CaptchaUtil captchaUtil;

    @Resource
    private JwtUtil jwtUtil;

    public void register(RegisterDTO dto) {
        if (!captchaUtil.verify(dto.getCaptchaKey(), dto.getCaptchaCode())) {
            throw new BizException("验证码错误或已过期");
        }
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count != null && count > 0) {
            throw new BizException("用户名已存在");
        }
        int role = dto.getRole() == null ? Role.USER.getCode() : dto.getRole();
        if (role == Role.MERCHANT.getCode()) {
            if (isBlank(dto.getBusinessLicenseUrl()) || isBlank(dto.getIdCardUrl())) {
                throw new BizException("商家注册需上传营业执照和身份证");
            }
        }
        if (role == Role.ADMIN.getCode()) {
            throw new BizException("管理员账号由系统创建");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setCity(dto.getCity());
        user.setGender(dto.getGender() == null ? 0 : dto.getGender());
        user.setBankAccount(dto.getBankAccount());
        user.setRole(role);
        user.setStatus(UserStatus.PENDING.getCode());
        user.setMerchantLevel(role == Role.MERCHANT.getCode() ? 1 : null);
        user.setBusinessLicenseUrl(dto.getBusinessLicenseUrl());
        user.setIdCardUrl(dto.getIdCardUrl());
        user.setBalance(BigDecimal.ZERO);
        user.setPoints(0);
        userMapper.insert(user);
    }

    public LoginVO login(LoginDTO dto) {
        if (!captchaUtil.verify(dto.getCaptchaKey(), dto.getCaptchaCode())) {
            throw new BizException("验证码错误或已过期");
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !encoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() != UserStatus.NORMAL.getCode()) {
            throw new BizException("账号待审核或已被封禁，请联系管理员");
        }
        String token = jwtUtil.create(user.getId(), user.getRole());
        user.setPassword(null);
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUser(user);
        return vo;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
