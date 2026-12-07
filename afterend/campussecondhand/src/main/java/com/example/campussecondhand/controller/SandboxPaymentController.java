package com.example.campussecondhand.controller;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.entity.Order;
import com.example.campussecondhand.entity.User;
import com.example.campussecondhand.repository.OrderRepository;
import com.example.campussecondhand.repository.UserRepository;
import com.example.campussecondhand.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments/alipay-sandbox")
public class SandboxPaymentController {
    static final String PAYMENT_METHOD = "ALIPAY_SANDBOX";
    private static final URI GATEWAY = URI.create("https://openapi-sandbox.dl.alipaydev.com/gateway.do");

    private final OrderRepository orders;
    private final UserRepository users;
    private final JwtUtil jwt;
    private final AlipayClient client;
    private final String returnUrl;

    public SandboxPaymentController(
            OrderRepository orders, UserRepository users, JwtUtil jwt,
            @Value("${CAMPUS_ALIPAY_SANDBOX_ENABLED:false}") boolean enabled,
            @Value("${spring.datasource.url:}") String databaseUrl,
            @Value("${CAMPUS_ALIPAY_APP_ID:}") String appId,
            @Value("${CAMPUS_ALIPAY_APP_PRIVATE_KEY:}") String privateKey,
            @Value("${CAMPUS_ALIPAY_PUBLIC_KEY:}") String alipayPublicKey,
            @Value("${CAMPUS_ALIPAY_RETURN_URL:http://127.0.0.1:5175/profile}") String returnUrl) {
        this.orders = orders;
        this.users = users;
        this.jwt = jwt;
        this.returnUrl = returnUrl;
        if (!enabled) {
            this.client = null;
            return;
        }
        if (!databaseUrl.matches("jdbc:mysql://127\\.0\\.0\\.1:3306/campus_secondhand_test(?:\\?.*)?")
                || appId.isBlank() || privateKey.isBlank() || alipayPublicKey.isBlank()) {
            throw new IllegalArgumentException("支付宝沙箱只可在独立验收库启用，并且需要完整的沙箱密钥");
        }
        this.client = new DefaultAlipayClient(GATEWAY.toString(), appId, privateKey, "JSON",
                "UTF-8", alipayPublicKey, "RSA2");
    }

    @GetMapping("/capabilities")
    public ApiResponse<Map<String, Boolean>> capabilities() {
        return ApiResponse.success("获取成功", Map.of("enabled", client != null));
    }

    @PostMapping("/{id}/checkout")
    @Transactional
    public ApiResponse<?> checkout(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (client == null) return ApiResponse.error(503, "支付宝沙箱未启用");
        Optional<User> buyer = authenticatedUser(authorization);
        if (buyer.isEmpty()) return ApiResponse.error(401, "请先登录");
        Order order = orders.lockById(id);
        if (order == null) return ApiResponse.error(404, "订单不存在");
        if (!buyer.get().getId().equals(order.getBuyerId())) return ApiResponse.error(403, "仅买家可发起支付");
        if (!Integer.valueOf(0).equals(order.getStatus()) || order.getPrice().signum() <= 0
                || order.getPaymentMethod() != null && !PAYMENT_METHOD.equals(order.getPaymentMethod())) {
            return ApiResponse.error(409, "订单状态不支持沙箱支付");
        }

        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(order.getOrderNo());
        model.setTotalAmount(order.getPrice().toPlainString());
        model.setSubject("校园二手交易沙箱测试");
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        model.setTimeoutExpress("15m");
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setBizModel(model);
        if (!returnUrl.isBlank()) {
            request.setReturnUrl(UriComponentsBuilder.fromUriString(returnUrl)
                    .replaceQueryParam("tab", "orders")
                    .replaceQueryParam("checkoutOrder", order.getId())
                    .build().toUriString());
        }

        try {
            String url = client.pageExecute(request, "GET").getBody();
            URI checkout = URI.create(url);
            if (!GATEWAY.getScheme().equals(checkout.getScheme()) || !GATEWAY.getHost().equals(checkout.getHost())
                    || !GATEWAY.getPath().equals(checkout.getPath()) || checkout.getUserInfo() != null
                    || (checkout.getPort() != -1 && checkout.getPort() != 443)) {
                return ApiResponse.error(502, "沙箱收银台地址无效");
            }
            order.setPaymentMethod(PAYMENT_METHOD);
            order.setUpdatedTime(LocalDateTime.now());
            orders.updateById(order);
            return ApiResponse.success("沙箱收银台已生成", Map.of("checkoutUrl", url));
        } catch (AlipayApiException | IllegalArgumentException e) {
            return ApiResponse.error(502, "无法生成沙箱收银台");
        }
    }

    @PostMapping("/{id}/refresh")
    @Transactional
    public ApiResponse<?> refresh(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (client == null) return ApiResponse.error(503, "支付宝沙箱未启用");
        Optional<User> buyer = authenticatedUser(authorization);
        if (buyer.isEmpty()) return ApiResponse.error(401, "请先登录");
        Order order = orders.lockById(id);
        if (order == null) return ApiResponse.error(404, "订单不存在");
        if (!buyer.get().getId().equals(order.getBuyerId())) return ApiResponse.error(403, "仅买家可查询支付");
        if (!PAYMENT_METHOD.equals(order.getPaymentMethod())) return ApiResponse.error(409, "此订单未发起沙箱支付");
        if (order.getPaidTime() != null) return ApiResponse.success("已核验", order);
        if (!Integer.valueOf(0).equals(order.getStatus())) return ApiResponse.error(409, "订单状态不支持核验");

        AlipayTradeQueryModel model = new AlipayTradeQueryModel();
        model.setOutTradeNo(order.getOrderNo());
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        request.setBizModel(model);
        try {
            AlipayTradeQueryResponse result = client.execute(request);
            if (!result.isSuccess()) return ApiResponse.error(409, "支付宝沙箱尚未返回成功交易");
            if (!"TRADE_SUCCESS".equals(result.getTradeStatus()) && !"TRADE_FINISHED".equals(result.getTradeStatus())) {
                return ApiResponse.error(409, "订单尚未支付成功");
            }
            if (!order.getOrderNo().equals(result.getOutTradeNo()) || result.getTradeNo() == null
                    || result.getTradeNo().isBlank() || result.getTotalAmount() == null
                    || order.getPrice().compareTo(new BigDecimal(result.getTotalAmount())) != 0) {
                return ApiResponse.error(409, "沙箱返回的订单或金额不一致");
            }
            LocalDateTime now = LocalDateTime.now();
            order.setStatus(1);
            order.setTransactionId(result.getTradeNo());
            order.setPaidTime(now);
            order.setUpdatedTime(now);
            orders.updateById(order);
            return ApiResponse.success("沙箱支付已核验", order);
        } catch (AlipayApiException | NumberFormatException e) {
            return ApiResponse.error(502, "暂时无法查询支付宝沙箱");
        }
    }

    private Optional<User> authenticatedUser(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) return Optional.empty();
        String username = jwt.getUsernameFromToken(authorization.substring(7));
        if (username == null) return Optional.empty();
        return users.findByUsername(username).filter(user -> Integer.valueOf(1).equals(user.getStatus()));
    }
}
