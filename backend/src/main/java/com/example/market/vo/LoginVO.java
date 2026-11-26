package com.example.market.vo;

import com.example.market.entity.User;
import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private User user;
}
