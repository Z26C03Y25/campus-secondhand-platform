package com.example.campussecondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.entity.Order;
import com.example.campussecondhand.entity.Product;
import com.example.campussecondhand.entity.User;
import com.example.campussecondhand.repository.OrderRepository;
import com.example.campussecondhand.repository.ProductRepository;
import com.example.campussecondhand.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class MarketplaceStatsController {
    private final UserRepository users;
    private final ProductRepository products;
    private final OrderRepository orders;

    public MarketplaceStatsController(UserRepository users, ProductRepository products, OrderRepository orders) {
        this.users = users;
        this.products = products;
        this.orders = orders;
    }

    @GetMapping("/api/marketplace/stats")
    public ApiResponse<Map<String, Long>> stats() {
        return ApiResponse.success("获取成功", Map.of(
                "registeredUsers", users.selectCount(new LambdaQueryWrapper<User>().eq(User::getDeleted, 0)),
                "availableProducts", products.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 0)),
                "completedOrders", orders.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3))
        ));
    }
}
