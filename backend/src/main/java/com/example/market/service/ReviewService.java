package com.example.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.market.common.BizException;
import com.example.market.dto.ReviewDTO;
import com.example.market.entity.MerchantReview;
import com.example.market.entity.Order;
import com.example.market.entity.ProductReview;
import com.example.market.enums.OrderStatus;
import com.example.market.mapper.MerchantReviewMapper;
import com.example.market.mapper.OrderMapper;
import com.example.market.mapper.ProductReviewMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ReviewService {

    @Resource
    private ProductReviewMapper productReviewMapper;

    @Resource
    private MerchantReviewMapper merchantReviewMapper;

    @Resource
    private OrderMapper orderMapper;

    public void reviewProduct(Long userId, Long orderId, ReviewDTO dto) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getBuyerId().equals(userId)) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != OrderStatus.FINISHED.getCode()) {
            throw new BizException("仅交易完成的订单可以评价");
        }
        Long count = productReviewMapper.selectCount(new LambdaQueryWrapper<ProductReview>()
                .eq(ProductReview::getOrderId, orderId));
        if (count != null && count > 0) {
            throw new BizException("该订单已评价");
        }
        ProductReview review = new ProductReview();
        review.setOrderId(orderId);
        review.setProductId(order.getProductId());
        review.setUserId(userId);
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        productReviewMapper.insert(review);
    }

    public void reviewMerchant(Long userId, Long merchantId, ReviewDTO dto) {
        MerchantReview review = new MerchantReview();
        review.setMerchantId(merchantId);
        review.setUserId(userId);
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        merchantReviewMapper.insert(review);
    }

    public List<ProductReview> listByProduct(Long productId) {
        return productReviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
                .eq(ProductReview::getProductId, productId).orderByDesc(ProductReview::getId));
    }

    public List<MerchantReview> listByMerchant(Long merchantId) {
        return merchantReviewMapper.selectList(new LambdaQueryWrapper<MerchantReview>()
                .eq(MerchantReview::getMerchantId, merchantId).orderByDesc(MerchantReview::getId));
    }

    public BigDecimal goodRate(Long merchantId) {
        Long total = merchantReviewMapper.selectCount(new LambdaQueryWrapper<MerchantReview>()
                .eq(MerchantReview::getMerchantId, merchantId));
        if (total == null || total == 0) {
            return BigDecimal.ZERO;
        }
        Long good = merchantReviewMapper.selectCount(new LambdaQueryWrapper<MerchantReview>()
                .eq(MerchantReview::getMerchantId, merchantId).ge(MerchantReview::getRating, 4));
        return BigDecimal.valueOf(good).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
}
