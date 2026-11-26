package com.example.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.market.common.BizException;
import com.example.market.common.UserContext;
import com.example.market.dto.ProductDTO;
import com.example.market.entity.Product;
import com.example.market.entity.ProductImage;
import com.example.market.entity.ProductReview;
import com.example.market.entity.User;
import com.example.market.enums.ProductStatus;
import com.example.market.enums.Role;
import com.example.market.mapper.ProductImageMapper;
import com.example.market.mapper.ProductMapper;
import com.example.market.mapper.ProductReviewMapper;
import com.example.market.mapper.UserMapper;
import com.example.market.vo.ProductDetailVO;
import com.example.market.vo.ProductVO;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final java.util.Set<String> SORT_KEYS = java.util.Set.of("price", "sales", "rating");
    private static final java.util.Set<String> ORDERS = java.util.Set.of("asc", "desc");

    @Resource
    private ProductMapper productMapper;

    @Resource
    private ProductImageMapper productImageMapper;

    @Resource
    private ProductReviewMapper productReviewMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private ReviewService reviewService;

    public void publish(ProductDTO dto) {
        Integer role = UserContext.role();
        if (role == null || role != Role.MERCHANT.getCode()) {
            throw new BizException(403, "仅商家可以发布商品");
        }
        Product p = new Product();
        p.setMerchantId(UserContext.userId());
        p.setCategoryId(dto.getCategoryId());
        p.setName(dto.getName());
        p.setOriginalPrice(dto.getOriginalPrice());
        p.setPrice(dto.getPrice());
        p.setSize(dto.getSize());
        p.setDescription(dto.getDescription());
        p.setAllowBargain(dto.getAllowBargain() == null ? 0 : dto.getAllowBargain());
        p.setStock(dto.getStock());
        p.setItemCondition(dto.getItemCondition());
        p.setStatus(ProductStatus.PENDING.getCode());
        p.setSalesCount(0);
        productMapper.insert(p);
        if (dto.getImages() != null) {
            int sort = 0;
            for (String url : dto.getImages()) {
                ProductImage img = new ProductImage();
                img.setProductId(p.getId());
                img.setImageUrl(url);
                img.setSort(sort++);
                productImageMapper.insert(img);
            }
        }
    }

    public void off(Long id) {
        Product p = getOwnedProduct(id);
        p.setStatus(ProductStatus.OFF.getCode());
        productMapper.updateById(p);
    }

    public void audit(Long id, boolean approved) {
        Product p = getById(id);
        p.setStatus(approved ? ProductStatus.ON_SALE.getCode() : ProductStatus.OFF.getCode());
        productMapper.updateById(p);
    }

    public IPage<ProductVO> search(long page, long size, String keyword, Long categoryId,
                                   String sortBy, String order) {
        String s = SORT_KEYS.contains(sortBy) ? sortBy : "rating";
        String o = ORDERS.contains(order == null ? "" : order.toLowerCase()) ? order.toLowerCase() : "desc";
        return productMapper.searchWithMerchant(new Page<>(page, size), keyword, categoryId, s, o);
    }

    public ProductDetailVO detail(Long id) {
        Product p = getById(id);
        ProductDetailVO vo = new ProductDetailVO();
        org.springframework.beans.BeanUtils.copyProperties(p, vo);
        User merchant = userMapper.selectById(p.getMerchantId());
        if (merchant != null) {
            vo.setMerchantName(merchant.getName());
            vo.setMerchantLevel(merchant.getMerchantLevel());
        }
        vo.setGoodRate(reviewService.goodRate(p.getMerchantId()));
        vo.setImages(productImageMapper.selectList(new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, id).orderByAsc(ProductImage::getSort))
                .stream().map(ProductImage::getImageUrl).collect(Collectors.toList()));
        vo.setReviews(productReviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
                .eq(ProductReview::getProductId, id).orderByDesc(ProductReview::getId)));
        return vo;
    }

    public Page<Product> listPending(long page, long size) {
        return productMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, ProductStatus.PENDING.getCode())
                        .orderByDesc(Product::getId));
    }

    public List<ProductVO> listShopProducts(Long merchantId) {
        User merchant = userMapper.selectById(merchantId);
        BigDecimal goodRate = reviewService.goodRate(merchantId);
        return productMapper.selectList(new LambdaQueryWrapper<Product>()
                        .eq(Product::getMerchantId, merchantId)
                        .eq(Product::getStatus, ProductStatus.ON_SALE.getCode())
                        .orderByDesc(Product::getId))
                .stream().map(p -> {
                    ProductVO vo = new ProductVO();
                    org.springframework.beans.BeanUtils.copyProperties(p, vo);
                    if (merchant != null) {
                        vo.setMerchantName(merchant.getName());
                        vo.setMerchantLevel(merchant.getMerchantLevel());
                    }
                    vo.setGoodRate(goodRate);
                    return vo;
                }).collect(Collectors.toList());
    }

    public List<Product> listMyProducts(Long merchantId) {
        return productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId).orderByDesc(Product::getId));
    }

    public Product getById(Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) {
            throw new BizException("商品不存在");
        }
        return p;
    }

    private Product getOwnedProduct(Long id) {
        Product p = getById(id);
        if (!p.getMerchantId().equals(UserContext.userId())) {
            throw new BizException(403, "无权操作该商品");
        }
        return p;
    }
}
