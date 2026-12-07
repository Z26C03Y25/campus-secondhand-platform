package com.example.campussecondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.dto.ViewedProduct;
import com.example.campussecondhand.entity.Product;
import com.example.campussecondhand.entity.User;
import com.example.campussecondhand.repository.UserRepository;
import com.example.campussecondhand.repository.OrderRepository;
import com.example.campussecondhand.entity.Order;
import com.example.campussecondhand.repository.ProductRepository;
import com.example.campussecondhand.service.ProductService;
import com.example.campussecondhand.util.JwtUtil;
import com.example.campussecondhand.util.ProductImages;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/browse")
    public ApiResponse<?> browse(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "") String condition,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "newest") String sort) {
        if (page < 1 || size < 1 || size > 32 || keyword.length() > 100
                || (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0)) {
            return ApiResponse.error(400, "分页或筛选参数无效");
        }
        var query = new QueryWrapper<Product>().eq("status", 0).gt("stock", 0)
                .eq(!category.isBlank() && !"all".equals(category), "category", category)
                .ge(minPrice != null, "price", minPrice)
                .le(maxPrice != null, "price", maxPrice);
        switch (condition) {
            case "new" -> query.in("`condition`", "new", "全新");
            case "like-new" -> query.in("`condition`", "like-new", "几乎全新");
            case "good" -> query.in("`condition`", "good", "轻微使用痕迹");
            case "fair" -> query.in("`condition`", "fair", "明显使用痕迹", "有磨损");
            default -> query.eq(!condition.isBlank(), "`condition`", condition);
        }
        if (!keyword.isBlank()) {
            String escaped = keyword.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_");
            String pattern = "%" + escaped + "%";
            query.apply("(LOWER(title) LIKE LOWER({0}) ESCAPE '!' OR LOWER(description) LIKE LOWER({0}) ESCAPE '!')", pattern);
        }
        switch (sort) {
            case "price-low" -> query.orderByAsc("price");
            case "price-high" -> query.orderByDesc("price");
            case "views" -> query.orderByDesc("view_count");
            default -> query.orderByDesc("created_time");
        }
        query.orderByDesc("id");
        Page<Product> result = productRepository.selectPage(new Page<>(page, size), query);
        result.getRecords().forEach(product -> product.setImages(ProductImages.cover(product.getImages())));
        return ApiResponse.success("获取成功", Map.of("items", result.getRecords(), "hasMore", page < result.getPages()));
    }

    @GetMapping("/history")
    public ApiResponse<?> history(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Optional<User> user = activeUser(authHeader);
        if (user.isEmpty()) return ApiResponse.error(401, "请先登录");
        List<ViewedProduct> products = productRepository.findViewedProducts(user.get().getId(), 30).stream()
                .map(p -> new ViewedProduct(p.id(), p.title(), p.price(), ProductImages.cover(p.images()), p.viewedAt()))
                .toList();
        return ApiResponse.success("获取成功", products);
    }

    @GetMapping("/{id}/edit")
    public ApiResponse<?> edit(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Optional<User> user = activeUser(authHeader);
        if (user.isEmpty()) return ApiResponse.error(401, "请先登录");
        Product product = productRepository.selectById(id);
        if (product == null || !user.get().getId().equals(product.getUserId())) {
            return ApiResponse.error(404, "找不到可编辑的商品");
        }
        return ApiResponse.success("获取成功", product);
    }

    @GetMapping("/{id}/card")
    public ApiResponse<?> card(@PathVariable Long id) {
        Product product = productRepository.selectById(id);
        if (product == null) return ApiResponse.error(404, "商品已移除");
        return ApiResponse.success("获取成功", new ProductCard(product.getId(), product.getUserId(),
                product.getTitle(), product.getPrice(), ProductImages.cover(product.getImages())));
    }

    private record ProductCard(Long id, Long userId, String title, BigDecimal price, String images) {}

    private Optional<User> activeUser(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return Optional.empty();
        String username = jwtUtil.getUsernameFromToken(authHeader.substring(7));
        if (username == null) return Optional.empty();
        return userRepository.findByUsername(username).filter(user -> Integer.valueOf(1).equals(user.getStatus()));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<?>> list() {
        List<Product> products = productService.findAllAvailable();
        products.forEach(p -> {
            User seller = userRepository.selectById(p.getUserId());
            if (seller != null) p.setSeller(seller);
        });
        return ResponseEntity.ok(ApiResponse.success("获取成功", products));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<?>> myProducts(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                return ResponseEntity.ok(ApiResponse.error(401, "无效的token"));
            }
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.error(401, "用户不存在"));
            }
            List<Product> products = productService.findByUserId(userOpt.get().getId());
            return ResponseEntity.ok(ApiResponse.success("获取成功", products));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(401, "无效的token"));
        }
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<?>> byCategory(@PathVariable String category) {
        List<Product> products = productService.findByCategory(category);
        products.forEach(p -> {
            User seller = userRepository.selectById(p.getUserId());
            if (seller != null) p.setSeller(seller);
        });
        return ResponseEntity.ok(ApiResponse.success("获取成功", products));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<?>> search(@RequestParam String keyword) {
        List<Product> products = productService.searchByKeyword(keyword);
        products.forEach(p -> {
            User seller = userRepository.selectById(p.getUserId());
            if (seller != null) p.setSeller(seller);
        });
        return ResponseEntity.ok(ApiResponse.success("获取成功", products));
    }

    @GetMapping("/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<?>> detail(@PathVariable Long id,
            @RequestParam(defaultValue = "true") boolean track,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Product product = track ? productService.findByIdWithViewCount(id) : productService.findById(id);
        if (product != null) {
            if (track) activeUser(authHeader).ifPresent(user -> productRepository.recordView(user.getId(), id));
            User seller = userRepository.selectById(product.getUserId());
            if (seller != null) product.setSeller(seller);
            return ResponseEntity.ok(ApiResponse.success("获取成功", product));
        }
        return ResponseEntity.ok(ApiResponse.error(404, "商品不存在"));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<?>> create(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> params) {
        try {
            // 从 token 中获取当前登录用户
            String token = authHeader.replace("Bearer ", "");
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                return ResponseEntity.ok(ApiResponse.error(401, "无效的token"));
            }
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.error(401, "用户不存在"));
            }
            Long userId = userOpt.get().getId();

            Object requestedStock = params.getOrDefault("stock", 1);
            if (!(requestedStock instanceof Integer stock) || stock < 1 || stock > 9999) {
                return ResponseEntity.ok(ApiResponse.error(400, "初始库存须为 1 至 9999 件"));
            }
            Product product = new Product();
            product.setStock(stock);
            product.setUserId(userId);
            product.setTitle((String) params.get("title"));
            product.setDescription((String) params.get("description"));
            product.setPrice(new BigDecimal(params.get("price").toString()));
            if (params.get("originalPrice") != null) {
                product.setOriginalPrice(new BigDecimal(params.get("originalPrice").toString()));
            }
            product.setCategory((String) params.get("category"));
            product.setCondition((String) params.get("condition"));
            product.setImages((String) params.get("images"));

            Product created = productService.create(product);
            return ResponseEntity.ok(ApiResponse.success("发布成功", created));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(500, "发布失败: " + e.getMessage()));
        }
    }

    @PutMapping("/update/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<?>> update(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, Object> params) {
        try {
            String username = authHeader != null && authHeader.startsWith("Bearer ")
                    ? jwtUtil.getUsernameFromToken(authHeader.substring(7)) : null;
            Optional<User> actor = username == null ? Optional.empty() : userRepository.findByUsername(username)
                    .filter(user -> Integer.valueOf(1).equals(user.getStatus()));
            if (actor.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.error(401, "未登录或登录已过期"));
            }
            Product product = productRepository.lockById(id);
            if (product == null) {
                return ResponseEntity.ok(ApiResponse.error(404, "商品不存在"));
            }

            if (!actor.get().getId().equals(product.getUserId())) {
                return ResponseEntity.ok(ApiResponse.error(403, "无权修改此商品"));
            }
            if (Integer.valueOf(2).equals(product.getStatus())) {
                return ResponseEntity.ok(ApiResponse.error(409, "已下架商品不可编辑"));
            }
            if (params.containsKey("stock")) {
                if (!(params.get("stock") instanceof Integer stock) || stock < 0 || stock > 9999) {
                    return ResponseEntity.ok(ApiResponse.error(400, "可售库存须为 0 至 9999 件"));
                }
                if (!product.getStock().equals(params.get("expectedStock")) && stock != product.getStock()) {
                    return ResponseEntity.ok(ApiResponse.error(409, "库存已变化，请重新打开编辑页后调整"));
                }
                product.setStock(stock);
                if (stock > 0) product.setStatus(0);
                else if (product.getStatus() == 0) product.setStatus(3);
            }
            if (params.get("title") != null) product.setTitle((String) params.get("title"));
            if (params.get("description") != null) product.setDescription((String) params.get("description"));
            if (params.get("price") != null) product.setPrice(new BigDecimal(params.get("price").toString()));
            if (params.get("originalPrice") != null) product.setOriginalPrice(new BigDecimal(params.get("originalPrice").toString()));
            if (params.get("category") != null) product.setCategory((String) params.get("category"));
            if (params.get("condition") != null) product.setCondition((String) params.get("condition"));
            if (params.get("images") != null) product.setImages((String) params.get("images"));

            Product updated = productService.update(product);
            if (params.containsKey("originalPrice") && params.get("originalPrice") == null) {
                productRepository.update(null, new UpdateWrapper<Product>().eq("id", id).set("original_price", null));
                updated.setOriginalPrice(null);
            }
            return ResponseEntity.ok(ApiResponse.success("更新成功", updated));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(500, "更新失败: " + e.getMessage()));
        }
    }

    @DeleteMapping("/delete/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<?>> delete(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                return ResponseEntity.ok(ApiResponse.error(401, "无效的token"));
            }
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.error(401, "用户不存在"));
            }

            Product product = productRepository.lockById(id);
            if (product == null) {
                return ResponseEntity.ok(ApiResponse.error(404, "商品不存在"));
            }
            if (!product.getUserId().equals(userOpt.get().getId())) {
                return ResponseEntity.ok(ApiResponse.error(403, "无权操作"));
            }

            if (hasOpenOrders(id)) return ResponseEntity.ok(ApiResponse.error(409, "请先处理未完成订单"));
            int deleted = productService.delete(id);
            if (deleted > 0) {
                return ResponseEntity.ok(ApiResponse.success("删除成功", null));
            }
            return ResponseEntity.ok(ApiResponse.error(404, "商品不存在"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(500, "删除失败"));
        }
    }

    private boolean hasOpenOrders(Long productId) {
        return orderRepository.selectCount(new QueryWrapper<Order>()
                .eq("product_id", productId).in("status", 0, 1, 2)) > 0;
    }

    @PutMapping("/sold/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<?>> markAsSold(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                return ResponseEntity.ok(ApiResponse.error(401, "无效的token"));
            }
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.error(401, "用户不存在"));
            }

            Product product = productRepository.lockById(id);
            if (product != null && !product.getUserId().equals(userOpt.get().getId())) {
                return ResponseEntity.ok(ApiResponse.error(403, "无权操作"));
            }

            if (hasOpenOrders(id)) return ResponseEntity.ok(ApiResponse.error(409, "请先处理未完成订单"));
            boolean success = productService.markAsSold(id);
            if (success) {
                return ResponseEntity.ok(ApiResponse.success("已标记为已售出", null));
            }
            return ResponseEntity.ok(ApiResponse.error(404, "商品不存在"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(500, "操作失败"));
        }
    }

}
