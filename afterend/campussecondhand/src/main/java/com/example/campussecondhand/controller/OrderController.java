package com.example.campussecondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.entity.Order;
import com.example.campussecondhand.entity.Product;
import com.example.campussecondhand.entity.User;
import com.example.campussecondhand.repository.OrderRepository;
import com.example.campussecondhand.repository.SellerReviewRepository;
import com.example.campussecondhand.repository.ProductRepository;
import com.example.campussecondhand.repository.UserRepository;
import com.example.campussecondhand.util.JwtUtil;
import com.example.campussecondhand.util.ProductImages;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private SellerReviewRepository sellerReviews;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private Optional<User> getUserFromToken(String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Optional.empty();
            }
            String token = authHeader.substring(7);
            String username = jwtUtil.getUsernameFromToken(token);
            return userRepository.findByUsername(username).filter(user -> Integer.valueOf(1).equals(user.getStatus()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @GetMapping("/sellers/{sellerId}/reputation")
    public ApiResponse<?> reputation(@RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long sellerId, @RequestParam(defaultValue = "1") int page) {
        if (getUserFromToken(authHeader).isEmpty()) return ApiResponse.error(401, "请先登录");
        User seller = userRepository.selectById(sellerId);
        if (seller == null) return ApiResponse.error(404, "卖家不存在");
        if (page < 1 || page > 1000) return ApiResponse.error(400, "页码无效");
        int size = 8;
        int offset = (page - 1) * size;
        var summary = sellerReviews.summarize(sellerId);
        return ApiResponse.success("获取成功", Map.of(
                "summary", summary,
                "sales", sellerReviews.findSales(sellerId, size, offset),
                "reviews", sellerReviews.findReviews(sellerId, size, offset),
                "hasMore", page * size < Math.max(summary.completedOrders(), summary.reviewCount())));
    }

    @PostMapping("/{id}/review")
    @Transactional
    public ApiResponse<?> review(@RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id, @RequestBody Map<String, Object> request) {
        Optional<User> actor = getUserFromToken(authHeader);
        if (actor.isEmpty()) return ApiResponse.error(401, "请先登录");
        if (!(request.get("rating") instanceof Integer rating) || rating < 1 || rating > 5
                || !(request.get("comment") instanceof String comment) || comment.length() > 500) {
            return ApiResponse.error(400, "请填写 1 至 5 分，评价最多 500 字");
        }
        Order order = orderRepository.lockById(id);
        Long actorId = actor.get().getId();
        if (order == null || (!actorId.equals(order.getBuyerId()) && !actorId.equals(order.getSellerId()))) {
            return ApiResponse.error(404, "找不到可评价的订单");
        }
        if (!Integer.valueOf(3).equals(order.getStatus())) {
            return ApiResponse.error(409, "订单完成后才能评价");
        }
        boolean buyer = actorId.equals(order.getBuyerId());
        int submitted = buyer ? sellerReviews.countForOrder(id) : sellerReviews.countBuyerReview(id);
        if (submitted > 0) return ApiResponse.error(409, "该订单已评价");
        if (buyer) sellerReviews.insert(id, rating, comment.trim());
        else sellerReviews.insertBuyerReview(id, rating, comment.trim());
        return ApiResponse.success("评价已提交", null);
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<?>> getMyOrders(@RequestHeader("Authorization") String authHeader) {
        Optional<User> userOpt = getUserFromToken(authHeader);
        if (userOpt.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.error(401, "未登录或登录已过期"));
        }
        Long userId = userOpt.get().getId();
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("buyer_id", userId).or().eq("seller_id", userId).orderByDesc("created_time", "id");
        List<Order> orders = orderRepository.selectList(wrapper);

        var reviewedOrders = new java.util.HashSet<>(sellerReviews.findReviewedOrders(userId));
        var received = new HashMap<Long, SellerReviewRepository.Received>();
        sellerReviews.findReceived(userId).forEach(review -> received.put(review.orderId(), review));
        // 转换为前端期望的格式
        List<Map<String, Object>> orderList = new ArrayList<>();
        for (Order order : orders) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("id", order.getOrderNo());
            orderMap.put("orderId", order.getId());
            boolean buyer = userId.equals(order.getBuyerId());
            orderMap.put("isBuyer", buyer);
            orderMap.put("reviewed", reviewedOrders.contains(order.getId()));
            orderMap.put("canReview", Integer.valueOf(3).equals(order.getStatus()) && !reviewedOrders.contains(order.getId()));
            orderMap.put("receivedReview", received.get(order.getId()));
            orderMap.put("canConfirm", buyer && canConfirmReceipt(order));
            orderMap.put("sandboxPayment", SandboxPaymentController.PAYMENT_METHOD.equals(order.getPaymentMethod()));
            orderMap.put("productId", order.getProductId());
            orderMap.put("quantity", order.getQuantity());

            // 获取商品信息
            Product product = productRepository.selectById(order.getProductId());
            orderMap.put("productAvailable", product != null);
            if (product != null) {
                orderMap.put("productTitle", product.getTitle());
                orderMap.put("productImage", ProductImages.cover(product.getImages()));
            } else {
                orderMap.put("productTitle", "商品已删除");
                orderMap.put("productImage", "");
            }

            orderMap.put("price", order.getPrice().toString());
            orderMap.put("status", order.getStatus());
            orderMap.put("createdAt", order.getCreatedTime().toString());
            orderMap.put("sellerId", order.getSellerId());
            orderMap.put("buyerId", order.getBuyerId());

            // 获取卖家信息
            User seller = userRepository.selectById(order.getSellerId());
            orderMap.put("sellerName", seller != null ? seller.getUsername() : "未知卖家");
            User buyerAccount = userRepository.selectById(order.getBuyerId());
            orderMap.put("buyerName", buyerAccount != null ? buyerAccount.getUsername() : "未知买家");

            orderList.add(orderMap);
        }

        return ResponseEntity.ok(ApiResponse.success("获取成功", orderList));
    }

    @GetMapping("/my/buyer")
    public ResponseEntity<ApiResponse<?>> getMyBuyerOrders(@RequestHeader("Authorization") String authHeader) {
        Optional<User> userOpt = getUserFromToken(authHeader);
        if (userOpt.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.error(401, "未登录或登录已过期"));
        }
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("buyer_id", userOpt.get().getId());
        List<Order> orders = orderRepository.selectList(wrapper);
        return ResponseEntity.ok(ApiResponse.success("获取成功", orders));
    }

    @GetMapping("/my/seller")
    public ResponseEntity<ApiResponse<?>> getMySellerOrders(@RequestHeader("Authorization") String authHeader) {
        Optional<User> userOpt = getUserFromToken(authHeader);
        if (userOpt.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.error(401, "未登录或登录已过期"));
        }
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("seller_id", userOpt.get().getId());
        List<Order> orders = orderRepository.selectList(wrapper);
        return ResponseEntity.ok(ApiResponse.success("获取成功", orders));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getOrderById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {
        Optional<User> userOpt = getUserFromToken(authHeader);
        if (userOpt.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.error(401, "未登录或登录已过期"));
        }
        Order order = orderRepository.selectById(id);
        if (order == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "订单不存在"));
        }
        Long userId = userOpt.get().getId();
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            return ResponseEntity.ok(ApiResponse.error(403, "无权访问此订单"));
        }
        return ResponseEntity.ok(ApiResponse.success("获取成功", order));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<ApiResponse<?>> createOrder(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> request) {
        Optional<User> userOpt = getUserFromToken(authHeader);
        if (userOpt.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.error(401, "未登录或登录已过期"));
        }

        Object requested = request.getOrDefault("quantity", 1);
        if (!(requested instanceof Integer quantity) || quantity < 1 || quantity > 9999) {
            return ResponseEntity.ok(ApiResponse.error(400, "购买数量须为 1 至 9999 件"));
        }
        Long productId;
        try {
            productId = Long.valueOf(String.valueOf(request.get("productId")));
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.error(400, "商品ID不能为空"));
        }

        Product product = productRepository.lockById(productId);
        if (product == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "商品不存在"));
        }
        Long buyerId = userOpt.get().getId();
        if (buyerId.equals(product.getUserId())) {
            return ResponseEntity.ok(ApiResponse.error(403, "不能购买自己发布的商品"));
        }
        if (!Integer.valueOf(0).equals(product.getStatus())) {
            return ResponseEntity.ok(ApiResponse.error(409, "商品已被预订或不可交易"));
        }
        if (product.getStock() < quantity) {
            return ResponseEntity.ok(ApiResponse.error(409, "库存不足，当前剩余 " + product.getStock() + " 件"));
        }
        BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        if (total.compareTo(new BigDecimal("9999999999.99")) > 0) {
            return ResponseEntity.ok(ApiResponse.error(400, "订单金额超出可支付范围，请减少购买数量"));
        }

        LocalDateTime now = LocalDateTime.now();
        Order order = new Order();
        order.setOrderNo("ORD" + UUID.randomUUID().toString().replace("-", ""));
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getUserId());
        order.setQuantity(quantity);
        order.setPrice(total);
        order.setStatus(0);
        order.setCreatedTime(now);
        order.setUpdatedTime(now);

        product.setStock(product.getStock() - quantity);
        if (product.getStock() == 0) product.setStatus(3);
        product.setUpdatedTime(now);
        productRepository.updateById(product);
        orderRepository.insert(order);
        return ResponseEntity.ok(ApiResponse.success("创建成功", order));
    }

    @PutMapping("/{id}/confirm")
    @Transactional
    public ResponseEntity<ApiResponse<?>> confirmOrder(
            @RequestHeader("Authorization") String authHeader, @PathVariable Long id) {
        return transition(authHeader, id, 3);
    }

    @PutMapping("/{id}/cancel")
    @Transactional
    public ResponseEntity<ApiResponse<?>> cancelOrder(
            @RequestHeader("Authorization") String authHeader, @PathVariable Long id) {
        return transition(authHeader, id, 4);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<?>> updateOrder(
            @RequestHeader("Authorization") String authHeader, @PathVariable Long id,
            @RequestBody Order request) {
        Integer status = request.getStatus();
        if (!Integer.valueOf(3).equals(status) && !Integer.valueOf(4).equals(status)) {
            return ResponseEntity.ok(ApiResponse.error(400, "仅支持确认或取消订单"));
        }
        return transition(authHeader, id, status);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<?>> deleteOrder(
            @RequestHeader("Authorization") String authHeader, @PathVariable Long id) {
        return transition(authHeader, id, 4);
    }

    private ResponseEntity<ApiResponse<?>> transition(String authHeader, Long id, int status) {
        Optional<User> actor = getUserFromToken(authHeader);
        if (actor.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.error(401, "未登录或登录已过期"));
        }
        Order order = orderRepository.lockById(id);
        if (order == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "订单不存在"));
        }
        Long userId = actor.get().getId();
        boolean buyer = userId.equals(order.getBuyerId());
        if (!buyer && (status == 3 || !userId.equals(order.getSellerId()))) {
            return ResponseEntity.ok(ApiResponse.error(403, "无权操作此订单"));
        }
        if (Integer.valueOf(status).equals(order.getStatus())) {
            return ResponseEntity.ok(ApiResponse.success("订单已处于目标状态", order));
        }
        int current = order.getStatus();
        boolean sandboxPayment = SandboxPaymentController.PAYMENT_METHOD.equals(order.getPaymentMethod());
        if (status == 3 && !canConfirmReceipt(order)) {
            return ResponseEntity.ok(ApiResponse.error(409, "订单支付成功后才能确认收货"));
        }
        if (status == 4 && (current != 0 || sandboxPayment)) {
            return ResponseEntity.ok(ApiResponse.error(409, "当前订单状态不支持此操作"));
        }
        Product product = productRepository.lockById(order.getProductId());
        if (status == 4 && product == null) {
            return ResponseEntity.ok(ApiResponse.error(409, "关联商品不存在，无法释放库存"));
        }
        LocalDateTime now = LocalDateTime.now();
        order.setStatus(status);
        order.setUpdatedTime(now);
        if (status == 3) {
            order.setCompletedTime(now);
        }
        orderRepository.updateById(order);
        if (status == 4) {
            productRepository.releaseStock(product.getId(), order.getQuantity());
        } else if (product != null && product.getStock() == 0 && product.getStatus() == 3) {
            product.setStatus(1);
            product.setSoldTime(now);
            product.setUpdatedTime(now);
            productRepository.updateById(product);
        }
        return ResponseEntity.ok(ApiResponse.success("订单状态已更新", order));
    }

    private boolean canConfirmReceipt(Order order) {
        return order.getPaidTime() != null
                && (Integer.valueOf(1).equals(order.getStatus()) || Integer.valueOf(2).equals(order.getStatus()));
    }

}
