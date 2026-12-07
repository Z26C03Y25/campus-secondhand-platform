package com.example.campussecondhand.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import com.example.campussecondhand.entity.Favorite;

public interface FavoriteRepository extends BaseMapper<Favorite> {
    @Insert("""
            INSERT INTO favorites (user_id, product_id, created_time, deleted)
            VALUES (#{userId}, #{productId}, CURRENT_TIMESTAMP, 0)
            ON DUPLICATE KEY UPDATE
                created_time = CASE WHEN deleted = 1 THEN CURRENT_TIMESTAMP ELSE created_time END,
                deleted = 0
            """)
    int activate(@Param("userId") Long userId, @Param("productId") Long productId);
}
