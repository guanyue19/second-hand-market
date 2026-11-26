package com.example.market.controller;

import com.example.market.common.Result;
import com.example.market.common.UserContext;
import com.example.market.dto.CartItemDTO;
import com.example.market.service.CartService;
import com.example.market.vo.CartItemVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Resource
    private CartService cartService;

    @PostMapping
    public Result<Void> add(@Validated @RequestBody CartItemDTO dto) {
        cartService.add(UserContext.userId(), dto);
        return Result.ok();
    }

    @GetMapping
    public Result<List<CartItemVO>> list() {
        return Result.ok(cartService.list(UserContext.userId()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        cartService.remove(UserContext.userId(), id);
        return Result.ok();
    }
}
