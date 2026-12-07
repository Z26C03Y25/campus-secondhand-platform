package com.example.campussecondhand.repository;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SellerReviewRepository {

    record Summary(long completedOrders, long reviewCount, BigDecimal averageRating) {}

    record Sale(Long orderId, Long productId, String title, Integer quantity, LocalDateTime completedAt) {}

    record Review(Long orderId, String title, Integer rating, String comment, LocalDateTime createdAt) {}

    @Select("""
            SELECT COUNT(o.id), COUNT(r.order_id), AVG(r.rating)
            FROM orders o LEFT JOIN seller_reviews r ON r.order_id = o.id
            WHERE o.deleted = 0 AND o.seller_id = #{sellerId} AND o.status = 3
            """)
    Summary summarize(Long sellerId);

    @Select("""
            SELECT o.id, p.id AS product_id, COALESCE(p.title, '商品已移除'), o.quantity,
                   COALESCE(o.completed_time, o.updated_time, o.created_time) AS completed_at
            FROM orders o LEFT JOIN products p ON p.id = o.product_id AND p.deleted = 0
            WHERE o.deleted = 0 AND o.seller_id = #{sellerId} AND o.status = 3
            ORDER BY o.completed_time DESC, o.id DESC LIMIT #{limit} OFFSET #{offset}
            """)
    List<Sale> findSales(@Param("sellerId") Long sellerId, @Param("limit") int limit, @Param("offset") int offset);

    @Select("""
            SELECT o.id, COALESCE(p.title, '商品已移除'), r.rating, r.comment, r.created_at
            FROM seller_reviews r JOIN orders o ON o.id = r.order_id
            LEFT JOIN products p ON p.id = o.product_id AND p.deleted = 0
            WHERE o.deleted = 0 AND o.seller_id = #{sellerId} AND o.status = 3
            ORDER BY r.created_at DESC, o.id DESC LIMIT #{limit} OFFSET #{offset}
            """)
    List<Review> findReviews(@Param("sellerId") Long sellerId, @Param("limit") int limit, @Param("offset") int offset);

    @Select("""
            SELECT r.order_id FROM seller_reviews r JOIN orders o ON o.id = r.order_id WHERE o.deleted = 0 AND o.buyer_id = #{userId}
            UNION
            SELECT r.order_id FROM buyer_reviews r JOIN orders o ON o.id = r.order_id WHERE o.deleted = 0 AND o.seller_id = #{userId}
            """)
    List<Long> findReviewedOrders(@Param("userId") Long userId);

    record Received(Long orderId, Integer rating, String comment) {}

    @Select("""
            SELECT o.id, b.rating, b.comment FROM buyer_reviews b JOIN orders o ON o.id = b.order_id WHERE o.deleted = 0 AND o.buyer_id = #{userId}
            UNION ALL
            SELECT o.id, s.rating, s.comment FROM seller_reviews s JOIN orders o ON o.id = s.order_id WHERE o.deleted = 0 AND o.seller_id = #{userId}
            """)
    List<Received> findReceived(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM buyer_reviews WHERE order_id = #{orderId}")
    int countBuyerReview(Long orderId);

    @Insert("INSERT INTO buyer_reviews (order_id, rating, comment) VALUES (#{orderId}, #{rating}, #{comment})")
    int insertBuyerReview(@Param("orderId") Long orderId, @Param("rating") int rating, @Param("comment") String comment);

    @Select("SELECT COUNT(*) FROM seller_reviews WHERE order_id = #{orderId}")
    int countForOrder(Long orderId);

    @Insert("INSERT INTO seller_reviews (order_id, rating, comment) VALUES (#{orderId}, #{rating}, #{comment})")
    int insert(@Param("orderId") Long orderId, @Param("rating") int rating, @Param("comment") String comment);
}
