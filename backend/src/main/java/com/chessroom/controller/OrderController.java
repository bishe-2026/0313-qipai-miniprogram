package com.chessroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.*;
import com.chessroom.entity.Order;
import com.chessroom.entity.OrderItem;
import com.chessroom.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 分页查询订单列表（管理端）
     */
    @GetMapping
    public Result<PageResult<Order>> getOrderList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentStatus) {
        if (!isAdmin(request)) {
            return Result.forbidden("仅管理员可查看订单列表");
        }
        Page<Order> result = orderService.getOrderList(page, size, roomId, status, paymentStatus);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize()));
    }

    /**
     * 获取当前用户的订单列表
     */
    @GetMapping("/my")
    public Result<List<Order>> getMyOrders(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Order> list = orderService.getUserOrders(userId);
        return Result.success(list);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Long id, HttpServletRequest request) {
        try {
            Order order = orderService.getOrderById(id);
            if (!canAccessOrder(request, order)) {
                return Result.forbidden("无权查看该订单");
            }
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建订单（开台）
     */
    @PostMapping
    public Result<Order> createOrder(HttpServletRequest request, @Valid @RequestBody OrderDTO dto) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            Order order = orderService.createOrder(userId, dto);
            return Result.success("开台成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 结束订单（结台）
     */
    @PostMapping("/{id}/end")
    public Result<Order> endOrder(@PathVariable Long id, HttpServletRequest request) {
        try {
            Order current = orderService.getOrderById(id);
            if (!canAccessOrder(request, current)) {
                return Result.forbidden("无权操作该订单");
            }
            Order order = orderService.endOrder(id);
            return Result.success("结台成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 支付订单（模拟支付）
     */
    @PostMapping("/{id}/pay")
    public Result<Void> payOrder(@PathVariable Long id, HttpServletRequest request, @Valid @RequestBody PayDTO dto) {
        try {
            Order current = orderService.getOrderById(id);
            if (!canAccessOrder(request, current)) {
                return Result.forbidden("无权支付该订单");
            }
            Long userId = (Long) request.getAttribute("userId");
            orderService.payOrder(id, userId, dto);
            return Result.successMessage("支付成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id, HttpServletRequest request) {
        try {
            Order current = orderService.getOrderById(id);
            if (!canAccessOrder(request, current)) {
                return Result.forbidden("无权取消该订单");
            }
            orderService.cancelOrder(id);
            return Result.successMessage("取消成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取包间当前订单
     */
    @GetMapping("/room/{roomId}/active")
    public Result<Order> getActiveOrderByRoom(@PathVariable Long roomId, HttpServletRequest request) {
        if (!isAdmin(request)) {
            return Result.forbidden("仅管理员可查看包间当前订单");
        }
        Order order = orderService.getActiveOrderByRoom(roomId);
        return Result.success(order);
    }

    /**
     * 实时计算订单费用
     */
    @GetMapping("/{id}/calculate")
    public Result<Order> calculateOrderAmount(@PathVariable Long id, HttpServletRequest request) {
        try {
            Order current = orderService.getOrderById(id);
            if (!canAccessOrder(request, current)) {
                return Result.forbidden("无权查看该订单费用");
            }
            Order order = orderService.calculateOrderAmount(id);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/items")
    public Result<List<OrderItem>> getOrderItems(@PathVariable Long id, HttpServletRequest request) {
        try {
            Order current = orderService.getOrderById(id);
            if (!canAccessOrder(request, current)) {
                return Result.forbidden("无权查看订单商品");
            }
            return Result.success(orderService.getOrderItems(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/items")
    public Result<Order> addOrderItem(@PathVariable Long id, HttpServletRequest request, @Valid @RequestBody OrderItemDTO dto) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            String userType = (String) request.getAttribute("userType");
            Order order = orderService.addOrderItem(id, dto, userId, userType);
            return Result.success("商品添加成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/items/{itemId}")
    public Result<Order> updateOrderItem(@PathVariable Long id, @PathVariable Long itemId, HttpServletRequest request,
                                         @Valid @RequestBody OrderItemDTO dto) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            String userType = (String) request.getAttribute("userType");
            Order order = orderService.updateOrderItem(id, itemId, dto, userId, userType);
            return Result.success("商品数量更新成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public Result<Order> deleteOrderItem(@PathVariable Long id, @PathVariable Long itemId, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            String userType = (String) request.getAttribute("userType");
            Order order = orderService.deleteOrderItem(id, itemId, userId, userType);
            return Result.success("商品删除成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private boolean isAdmin(HttpServletRequest request) {
        return "admin".equals(request.getAttribute("userType"));
    }

    private boolean canAccessOrder(HttpServletRequest request, Order order) {
        if (order == null) {
            return false;
        }
        if (isAdmin(request)) {
            return true;
        }
        if (!"user".equals(request.getAttribute("userType"))) {
            return false;
        }
        Long currentUserId = (Long) request.getAttribute("userId");
        return currentUserId != null && currentUserId.equals(order.getUserId());
    }
}
