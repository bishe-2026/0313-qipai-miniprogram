package com.chessroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.OrderDTO;
import com.chessroom.dto.OrderItemDTO;
import com.chessroom.dto.PayDTO;
import com.chessroom.entity.Order;
import com.chessroom.entity.OrderItem;

import java.util.List;

public interface OrderService {

    /**
     * 分页查询订单列表（管理端）
     */
    Page<Order> getOrderList(Integer page, Integer size, Long roomId, String status, String paymentStatus);

    /**
     * 获取用户的订单列表
     */
    List<Order> getUserOrders(Long userId);

    /**
     * 获取订单详情
     */
    Order getOrderById(Long id);

    /**
     * 创建订单（开台）
     */
    Order createOrder(Long userId, OrderDTO dto);

    /**
     * 结束订单（结台）
     */
    Order endOrder(Long id);

    /**
     * 支付订单（模拟支付）
     */
    void payOrder(Long id, Long userId, PayDTO dto);

    /**
     * 取消订单
     */
    void cancelOrder(Long id);

    /**
     * 获取进行中的订单
     */
    Order getActiveOrderByRoom(Long roomId);

    /**
     * 计算订单费用
     */
    Order calculateOrderAmount(Long id);

    /**
     * 获取订单商品明细
     */
    List<OrderItem> getOrderItems(Long orderId);

    /**
     * 给订单添加商品
     */
    Order addOrderItem(Long orderId, OrderItemDTO dto, Long currentUserId, String currentUserType);

    /**
     * 更新订单商品数量
     */
    Order updateOrderItem(Long orderId, Long itemId, OrderItemDTO dto, Long currentUserId, String currentUserType);

    /**
     * 删除订单商品
     */
    Order deleteOrderItem(Long orderId, Long itemId, Long currentUserId, String currentUserType);
}
