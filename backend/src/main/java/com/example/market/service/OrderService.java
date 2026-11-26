package com.example.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.market.common.BizException;
import com.example.market.dto.OrderCreateDTO;
import com.example.market.entity.CartItem;
import com.example.market.entity.Order;
import com.example.market.entity.Product;
import com.example.market.entity.ProductImage;
import com.example.market.entity.User;
import com.example.market.enums.OrderStatus;
import com.example.market.enums.ProductStatus;
import com.example.market.mapper.CartItemMapper;
import com.example.market.mapper.OrderMapper;
import com.example.market.mapper.ProductImageMapper;
import com.example.market.mapper.ProductMapper;
import com.example.market.mapper.UserMapper;
import com.example.market.util.OrderNoGenerator;
import com.example.market.vo.OrderVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private CartItemMapper cartItemMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private ProductImageMapper productImageMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private WalletService walletService;

    @Resource
    private PointsService pointsService;

    @Transactional(rollbackFor = Exception.class)
    public List<Long> create(Long userId, OrderCreateDTO dto) {
        List<CartItem> items = getOwnedCartItems(userId, dto.getCartItemIds());
        if (items.isEmpty()) {
            throw new BizException("请选择要结算的商品");
        }

        User buyer = userMapper.selectById(userId);
        BigDecimal subtotal = BigDecimal.ZERO;
        List<BigDecimal> itemTotals = new ArrayList<>();
        for (CartItem item : items) {
            Product p = productMapper.selectById(item.getProductId());
            if (p == null || p.getStatus() != ProductStatus.ON_SALE.getCode()) {
                throw new BizException("商品不存在或未上架：" + (p == null ? item.getProductId() : p.getName()));
            }
            BigDecimal total = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            itemTotals.add(total);
            subtotal = subtotal.add(total);
        }

        int usePoints = dto.getUsePoints() == null ? 0 : Math.max(0, dto.getUsePoints());
        BigDecimal discount = BigDecimal.ZERO;
        int pointsUsed = 0;
        if (usePoints > 0 && buyer.getPoints() != null && buyer.getPoints() > 0) {
            int pts = Math.min(usePoints, buyer.getPoints());
            BigDecimal maxDiscount = BigDecimal.valueOf(pts)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            discount = maxDiscount.min(subtotal);
            pointsUsed = discount.multiply(BigDecimal.valueOf(100)).intValue();
            if (pointsUsed > 0) {
                pointsService.deduct(userId, pointsUsed, "订单积分抵扣");
            }
        }

        List<Long> orderIds = new ArrayList<>();
        BigDecimal allocated = BigDecimal.ZERO;
        for (int i = 0; i < items.size(); i++) {
            CartItem item = items.get(i);
            Product p = productMapper.selectById(item.getProductId());
            BigDecimal itemTotal = itemTotals.get(i);
            BigDecimal itemDiscount;
            if (i == items.size() - 1) {
                itemDiscount = discount.subtract(allocated);
            } else {
                itemDiscount = discount.compareTo(BigDecimal.ZERO) > 0 && subtotal.compareTo(BigDecimal.ZERO) > 0
                        ? discount.multiply(itemTotal).divide(subtotal, 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
            }
            allocated = allocated.add(itemDiscount);
            BigDecimal paid = itemTotal.subtract(itemDiscount);

            int rows = productMapper.lockStock(p.getId(), item.getQuantity());
            if (rows == 0) {
                throw new BizException("商品库存不足：" + p.getName());
            }

            Order order = new Order();
            order.setOrderNo(OrderNoGenerator.next());
            order.setBuyerId(userId);
            order.setMerchantId(p.getMerchantId());
            order.setProductId(p.getId());
            order.setQuantity(item.getQuantity());
            order.setUnitPrice(p.getPrice());
            order.setTotalAmount(paid);
            order.setDiscountAmount(itemDiscount);
            order.setStatus(OrderStatus.WAIT_RECEIVE.getCode());
            orderMapper.insert(order);

            if (paid.compareTo(BigDecimal.ZERO) > 0) {
                walletService.freeze(userId, paid, order.getId());
            }
            orderIds.add(order.getId());
        }

        cartItemMapper.deleteBatchIds(dto.getCartItemIds());
        return orderIds;
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getBuyerId().equals(userId)) {
            throw new BizException("订单不存在");
        }
        doConfirm(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void autoConfirmTimeoutOrders() {
        List<Order> list = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.WAIT_RECEIVE.getCode())
                .lt(Order::getCreatedAt, LocalDateTime.now().minusDays(7)));
        for (Order order : list) {
            doConfirm(order);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void applyRefund(Long userId, Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getBuyerId().equals(userId)) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != OrderStatus.FINISHED.getCode()) {
            throw new BizException("当前订单状态不允许申请退货");
        }
        if (order.getReceivedAt() == null
                || order.getReceivedAt().plusHours(24).isBefore(LocalDateTime.now())) {
            throw new BizException("已超过收货 24 小时，不能申请退货");
        }
        order.setStatus(OrderStatus.REFUNDING.getCode());
        orderMapper.updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void auditRefund(Long merchantId, Long orderId, boolean approved) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getMerchantId().equals(merchantId)) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != OrderStatus.REFUNDING.getCode()) {
            throw new BizException("订单未处于退货审核状态");
        }
        if (approved) {
            walletService.refund(order.getBuyerId(), order.getTotalAmount(), order.getId());
            Product p = productMapper.selectById(order.getProductId());
            if (p != null) {
                productMapper.restoreStock(p.getId(), order.getQuantity());
                p.setStatus(ProductStatus.ON_SALE.getCode());
                productMapper.updateById(p);
            }
            order.setStatus(OrderStatus.REFUNDED.getCode());
        } else {
            order.setStatus(OrderStatus.FINISHED.getCode());
        }
        orderMapper.updateById(order);
    }

    public List<OrderVO> listMy(Long userId) {
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getMerchantId, userId))
                .orderByDesc(Order::getId));
        List<OrderVO> result = new ArrayList<>();
        for (Order o : orders) {
            OrderVO vo = new OrderVO();
            org.springframework.beans.BeanUtils.copyProperties(o, vo);
            Product p = productMapper.selectById(o.getProductId());
            if (p != null) {
                vo.setProductName(p.getName());
                List<ProductImage> imgs = productImageMapper.selectList(new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, p.getId()).orderByAsc(ProductImage::getSort));
                vo.setProductImage(imgs.isEmpty() ? null : imgs.get(0).getImageUrl());
            }
            User merchant = userMapper.selectById(o.getMerchantId());
            if (merchant != null) {
                vo.setMerchantName(merchant.getName());
            }
            result.add(vo);
        }
        return result;
    }

    private List<CartItem> getOwnedCartItems(Long userId, List<Long> ids) {
        List<CartItem> items = cartItemMapper.selectBatchIds(ids);
        for (CartItem item : items) {
            if (!item.getUserId().equals(userId)) {
                throw new BizException("购物车条目无效");
            }
        }
        return items;
    }

    private void doConfirm(Order order) {
        if (order.getStatus() != OrderStatus.WAIT_RECEIVE.getCode()) {
            throw new BizException("订单状态不允许确认收货");
        }
        LocalDateTime now = LocalDateTime.now();
        order.setReceivedAt(now);
        order.setConfirmAt(now);
        order.setStatus(OrderStatus.FINISHED.getCode());
        orderMapper.updateById(order);

        walletService.settle(order);

        int points = order.getTotalAmount().setScale(0, RoundingMode.DOWN).intValue();
        if (points > 0) {
            pointsService.earn(order.getBuyerId(), points, "订单" + order.getOrderNo() + "消费积分");
        }

        Product p = productMapper.selectById(order.getProductId());
        if (p != null) {
            p.setStatus(ProductStatus.SOLD.getCode());
            p.setSalesCount((p.getSalesCount() == null ? 0 : p.getSalesCount()) + order.getQuantity());
            productMapper.updateById(p);
        }
    }
}
