package com.example.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.market.entity.Product;
import com.example.market.vo.ProductVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ProductMapper extends BaseMapper<Product> {

    @Update("UPDATE products SET stock = stock - #{qty}, status = 2 " +
            "WHERE id = #{id} AND stock >= #{qty} AND status = 1")
    int lockStock(@Param("id") Long id, @Param("qty") int qty);

    @Update("UPDATE products SET stock = stock + #{qty} WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("qty") int qty);

    IPage<ProductVO> searchWithMerchant(IPage<ProductVO> page,
                                        @Param("keyword") String keyword,
                                        @Param("categoryId") Long categoryId,
                                        @Param("sortBy") String sortBy,
                                        @Param("order") String order);

    List<ProductVO> searchWithMerchant(@Param("keyword") String keyword,
                                       @Param("categoryId") Long categoryId,
                                       @Param("sortBy") String sortBy,
                                       @Param("order") String order);
}
