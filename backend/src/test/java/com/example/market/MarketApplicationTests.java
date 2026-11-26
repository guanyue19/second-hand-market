package com.example.market;

import com.example.market.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import jakarta.annotation.Resource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
class MarketApplicationTests {

    @Resource
    private UserMapper userMapper;

    @Test
    void contextLoadsAndMapperWorks() {
        assertNotNull(userMapper);
        userMapper.selectCount(null);
    }
}
