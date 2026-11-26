package com.example.market.controller;

import com.example.market.common.Result;
import com.example.market.dto.LoginDTO;
import com.example.market.dto.RegisterDTO;
import com.example.market.service.AuthService;
import com.example.market.util.CaptchaUtil;
import com.example.market.vo.LoginVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    @Resource
    private CaptchaUtil captchaUtil;

    @GetMapping("/captcha")
    public Result<CaptchaUtil.CaptchaResult> captcha() {
        return Result.ok(captchaUtil.generate());
    }

    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }
}
