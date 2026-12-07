package com.example.campussecondhand.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.campussecondhand.entity.Order;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface OrderRepository extends BaseMapper<Order> {
    @Select("SELECT * FROM orders WHERE id = #{id} AND deleted = 0 FOR UPDATE")
    Order lockById(@Param("id") Long id);
}
