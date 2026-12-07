package com.example.campussecondhand.controller;

import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.entity.Message;
import com.example.campussecondhand.entity.Product;
import com.example.campussecondhand.entity.User;
import com.example.campussecondhand.repository.MessageRepository;
import com.example.campussecondhand.repository.UserRepository;
import com.example.campussecondhand.service.MessageService;
import com.example.campussecondhand.service.ProductService;
import com.example.campussecondhand.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/inbox")
    public ApiResponse<?> inbox(@RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(required = false) Long beforeId, @RequestParam(defaultValue = "12") int limit) {
        var user = activeUser(authHeader);
        if (user.isEmpty()) return ApiResponse.error(401, "请先登录");
        int size = Math.max(1, Math.min(limit, 24));
        var items = messageRepository.findInbox(user.get().getId(), beforeId, size + 1);
        return ApiResponse.success("获取成功", Map.of("items", items.stream().limit(size).toList(),
                "hasMore", items.size() > size));
    }

    @GetMapping("/conversation/{otherUserId}/page")
    public ApiResponse<?> conversationPage(@PathVariable Long otherUserId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(required = false) Long beforeId, @RequestParam(defaultValue = "12") int limit) {
        var user = activeUser(authHeader);
        if (user.isEmpty()) return ApiResponse.error(401, "请先登录");
        int size = Math.max(1, Math.min(limit, 24));
        var userId = user.get().getId();
        var items = messageRepository.findConversationPage(userId, otherUserId, beforeId, size + 1);
        var data = new java.util.HashMap<String, Object>();
        data.put("items", items.stream().limit(size).toList());
        data.put("hasMore", items.size() > size);
        if (beforeId == null) data.put("productId", messageRepository.findLatestProduct(userId, otherUserId));
        return ApiResponse.success("获取成功", data);
    }

    @PutMapping("/conversation/{otherUserId}/read")
    public ApiResponse<?> readConversation(@PathVariable Long otherUserId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        var user = activeUser(authHeader);
        if (user.isEmpty()) return ApiResponse.error(401, "请先登录");
        messageRepository.markConversationRead(user.get().getId(), otherUserId);
        return ApiResponse.success("已标记为已读");
    }

    private Optional<User> activeUser(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return Optional.empty();
        String username = jwtUtil.getUsernameFromToken(authHeader.substring(7));
        if (username == null) return Optional.empty();
        return userRepository.findByUsername(username).filter(user -> Integer.valueOf(1).equals(user.getStatus()));
    }

    @GetMapping("/received")
    public ResponseEntity<ApiResponse<?>> receivedMessages(@RequestHeader("Authorization") String authHeader) {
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
            List<Message> messages = messageService.findByReceiverId(userOpt.get().getId());
            return ResponseEntity.ok(ApiResponse.success("获取成功", messages));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(401, "无效的token"));
        }
    }

    @GetMapping("/sent")
    public ResponseEntity<ApiResponse<?>> sentMessages(@RequestHeader("Authorization") String authHeader) {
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
            List<Message> messages = messageService.findBySenderId(userOpt.get().getId());
            return ResponseEntity.ok(ApiResponse.success("获取成功", messages));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(401, "无效的token"));
        }
    }

    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<ApiResponse<?>> conversation(
            @PathVariable Long otherUserId,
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
            List<Message> messages = messageService.findConversation(userOpt.get().getId(), otherUserId);
            return ResponseEntity.ok(ApiResponse.success("获取成功", messages));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(401, "无效的token"));
        }
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<?>> unreadCount(@RequestHeader("Authorization") String authHeader) {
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
            int count = messageService.countUnread(userOpt.get().getId());
            return ResponseEntity.ok(ApiResponse.success("获取成功", Map.of("count", count)));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(401, "无效的token"));
        }
    }

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<?>> send(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> params) {
        try {
            Optional<User> userOpt = activeUser(authHeader);
            if (userOpt.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.error(401, "用户不存在"));
            }

            Message message = new Message();
            message.setSenderId(userOpt.get().getId());
            Long receiverId = Long.valueOf(String.valueOf(params.get("receiverId")));
            User receiver = userRepository.selectById(receiverId);
            if (receiverId.equals(message.getSenderId()) || receiver == null || !Integer.valueOf(1).equals(receiver.getStatus())) {
                return ResponseEntity.ok(ApiResponse.error(400, "收件人不可用"));
            }
            message.setReceiverId(receiverId);
            if (params.get("productId") != null) {
                Long productId = Long.valueOf(String.valueOf(params.get("productId")));
                Product product = productService.findById(productId);
                if (product == null || (!receiverId.equals(product.getUserId())
                        && !message.getSenderId().equals(product.getUserId()))) {
                    return ResponseEntity.ok(ApiResponse.error(400, "商品与会话无关"));
                }
                message.setProductId(productId);
            }
            if (!(params.get("content") instanceof String content) || !validContent(content)) {
                return ResponseEntity.ok(ApiResponse.error(400, "请输入不超过 1000 字的消息或选择可用图片"));
            }
            message.setContent(content);

            Message sent = messageService.send(message);
            return ResponseEntity.ok(ApiResponse.success("发送成功", sent));
        } catch (NumberFormatException e) {
            return ResponseEntity.ok(ApiResponse.error(400, "会话参数无效"));
        }
    }

    private boolean validContent(String content) {
        if (!content.startsWith("data:")) return !content.isBlank() && content.length() <= 1000;
        String prefix = "data:image/jpeg;base64,";
        if (!content.startsWith(prefix) || content.length() > 60000) return false;
        try {
            byte[] bytes = Base64.getDecoder().decode(content.substring(prefix.length()));
            return bytes.length > 4 && bytes[0] == (byte) 0xff && bytes[1] == (byte) 0xd8
                    && bytes[bytes.length - 2] == (byte) 0xff && bytes[bytes.length - 1] == (byte) 0xd9;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @PutMapping("/read/{id}")
    public ResponseEntity<ApiResponse<?>> markAsRead(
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

            Message message = messageService.findById(id);
            if (message == null) {
                return ResponseEntity.ok(ApiResponse.error(404, "消息不存在"));
            }
            if (!userOpt.get().getId().equals(message.getReceiverId())) {
                return ResponseEntity.ok(ApiResponse.error(403, "无权操作"));
            }
            boolean success = messageService.markAsRead(id);
            if (success) {
                return ResponseEntity.ok(ApiResponse.success("已标记为已读", null));
            }
            return ResponseEntity.ok(ApiResponse.error(404, "消息不存在"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(500, "操作失败"));
        }
    }

    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<?>> markAllAsRead(@RequestHeader("Authorization") String authHeader) {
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

            messageService.markAllAsRead(userOpt.get().getId());
            return ResponseEntity.ok(ApiResponse.success("已全部标记为已读", null));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(500, "操作失败"));
        }
    }

    @DeleteMapping("/delete/{id}")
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

            Message message = messageService.findById(id);
            if (message == null) {
                return ResponseEntity.ok(ApiResponse.error(404, "消息不存在"));
            }
            Long userId = userOpt.get().getId();
            if (!message.getSenderId().equals(userId) && !message.getReceiverId().equals(userId)) {
                return ResponseEntity.ok(ApiResponse.error(403, "无权操作"));
            }

            int deleted = messageService.delete(id);
            if (deleted > 0) {
                return ResponseEntity.ok(ApiResponse.success("删除成功", null));
            }
            return ResponseEntity.ok(ApiResponse.error(404, "消息不存在"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(500, "删除失败"));
        }
    }
}
