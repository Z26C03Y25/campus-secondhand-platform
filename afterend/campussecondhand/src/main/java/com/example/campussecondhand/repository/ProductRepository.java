package com.example.campussecondhand.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.campussecondhand.entity.Product;
import com.example.campussecondhand.dto.ViewedProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface ProductRepository extends BaseMapper<Product> {

    @Select("SELECT * FROM products WHERE deleted = 0 AND status = 0 ORDER BY created_time DESC")
    List<Product> findAllAvailable();

    @Select("SELECT * FROM products WHERE deleted = 0 AND user_id = #{userId} ORDER BY created_time DESC")
    List<Product> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM products WHERE deleted = 0 AND category = #{category} AND status = 0 ORDER BY created_time DESC")
    List<Product> findByCategory(@Param("category") String category);

    @Select("SELECT * FROM products WHERE deleted = 0 AND title LIKE CONCAT('%', #{keyword}, '%') AND status = 0 ORDER BY created_time DESC")
    List<Product> searchByKeyword(@Param("keyword") String keyword);

    @Select("SELECT * FROM products WHERE id = #{id} AND deleted = 0")
    Product findById(@Param("id") Long id);

    @Select("SELECT * FROM products WHERE id = #{id} AND deleted = 0 FOR UPDATE")
    Product lockById(@Param("id") Long id);

    @Update("""
            UPDATE products SET stock = stock + #{quantity},
                sold_time = CASE WHEN status IN (2, 4, 5) THEN sold_time ELSE NULL END,
                status = CASE WHEN status IN (2, 4, 5) THEN status ELSE 0 END, updated_time = CURRENT_TIMESTAMP
            WHERE id = #{id} AND deleted = 0
            """)
    int releaseStock(@Param("id") Long id, @Param("quantity") int quantity);

    @Update("UPDATE products SET view_count = COALESCE(view_count, 0) + 1 WHERE id = #{id} AND deleted = 0")
    int incrementViewCount(@Param("id") Long id);

    @Update("""
            INSERT INTO product_views (user_id, product_id, viewed_at)
            VALUES (#{userId}, #{productId}, CURRENT_TIMESTAMP)
            ON DUPLICATE KEY UPDATE viewed_at = CURRENT_TIMESTAMP
            """)
    int recordView(@Param("userId") Long userId, @Param("productId") Long productId);

    @Select("""
            SELECT p.id, p.title, p.price, p.images, v.viewed_at
            FROM product_views v JOIN products p ON p.id = v.product_id AND p.deleted = 0
            WHERE v.user_id = #{userId}
            ORDER BY v.viewed_at DESC, p.id DESC LIMIT #{limit}
            """)
    List<ViewedProduct> findViewedProducts(@Param("userId") Long userId, @Param("limit") int limit);
}
