package com.example.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.market.common.BizException;
import com.example.market.dto.CartItemDTO;
import com.example.market.entity.CartItem;
import com.example.market.entity.Product;
import com.example.market.entity.ProductImage;
import com.example.market.mapper.CartItemMapper;
import com.example.market.mapper.ProductImageMapper;
import com.example.market.mapper.ProductMapper;
import com.example.market.vo.CartItemVO;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    @Resource
    private CartItemMapper cartItemMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private ProductImageMapper productImageMapper;

    public void add(Long userId, CartItemDTO dto) {
        CartItem exist = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, dto.getProductId()));
        if (exist != null) {
            exist.setQuantity(exist.getQuantity() + dto.getQuantity());
            cartItemMapper.updateById(exist);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(dto.getProductId());
            item.setQuantity(dto.getQuantity());
            cartItemMapper.insert(item);
        }
    }

    public List<CartItemVO> list(Long userId) {
        List<CartItem> items = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId).orderByDesc(CartItem::getId));
        List<CartItemVO> result = new ArrayList<>();
        for (CartItem item : items) {
            Product p = productMapper.selectById(item.getProductId());
            if (p == null) {
                continue;
            }
            CartItemVO vo = new CartItemVO();
            org.springframework.beans.BeanUtils.copyProperties(item, vo);
            vo.setProductName(p.getName());
            vo.setPrice(p.getPrice());
            vo.setStock(p.getStock());
            List<ProductImage> imgs = productImageMapper.selectList(new LambdaQueryWrapper<ProductImage>()
                    .eq(ProductImage::getProductId, p.getId()).orderByAsc(ProductImage::getSort));
            vo.setImage(imgs.isEmpty() ? null : imgs.get(0).getImageUrl());
            result.add(vo);
        }
        return result;
    }

    public void remove(Long userId, Long id) {
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getId, id).eq(CartItem::getUserId, userId));
    }

    public List<CartItem> getOwnedItems(Long userId, List<Long> ids) {
        List<CartItem> items = cartItemMapper.selectBatchIds(ids);
        for (CartItem item : items) {
            if (!item.getUserId().equals(userId)) {
                throw new BizException("购物车条目无效");
            }
        }
        return items;
    }
}
