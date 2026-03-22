package com.chessroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.OrderDTO;
import com.chessroom.dto.OrderItemDTO;
import com.chessroom.dto.PayDTO;
import com.chessroom.entity.MemberLevel;
import com.chessroom.entity.Order;
import com.chessroom.entity.OrderItem;
import com.chessroom.entity.Product;
import com.chessroom.entity.ProductStockLog;
import com.chessroom.entity.Reservation;
import com.chessroom.entity.Room;
import com.chessroom.entity.User;
import com.chessroom.mapper.MemberLevelMapper;
import com.chessroom.mapper.OrderItemMapper;
import com.chessroom.mapper.OrderMapper;
import com.chessroom.mapper.ProductMapper;
import com.chessroom.mapper.ProductStockLogMapper;
import com.chessroom.mapper.ReservationMapper;
import com.chessroom.mapper.RoomMapper;
import com.chessroom.mapper.UserMapper;
import com.chessroom.service.OrderService;
import com.chessroom.websocket.WebSocketNotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MemberLevelMapper memberLevelMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductStockLogMapper productStockLogMapper;

    @Autowired
    private WebSocketNotifyService webSocketNotifyService;

    @Override
    public Page<Order> getOrderList(Integer page, Integer size, Long roomId, String status, String paymentStatus) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        if (roomId != null) {
            wrapper.eq(Order::getRoomId, roomId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Order::getStatus, status);
        }
        if (StringUtils.hasText(paymentStatus)) {
            wrapper.eq(Order::getPaymentStatus, paymentStatus);
        }
        wrapper.orderByDesc(Order::getCreatedAt);

        Page<Order> result = orderMapper.selectPage(pageParam, wrapper);
        for (Order order : result.getRecords()) {
            fillOrderInfo(order, false);
        }
        return result;
    }

    @Override
    public List<Order> getUserOrders(Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedAt);

        List<Order> list = orderMapper.selectList(wrapper);
        for (Order order : list) {
            fillOrderInfo(order, true); // Change false to true to eagerly load items for the order list page
        }
        return list;
    }

    @Override
    public Order getOrderById(Long id) {
        Order order = getRequiredOrder(id);
        fillOrderInfo(order, true);
        return order;
    }

    @Override
    @Transactional
    public Order createOrder(Long userId, OrderDTO dto) {
        Room room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw new RuntimeException("包间不存在");
        }
        if (!"available".equals(room.getStatus())) {
            throw new RuntimeException("包间当前不可用");
        }

        Order activeOrder = getActiveOrderByRoom(dto.getRoomId());
        if (activeOrder != null) {
            throw new RuntimeException("该包间已有进行中的订单");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setRoomId(dto.getRoomId());
        order.setReservationId(dto.getReservationId());
        order.setStartTime(LocalDateTime.now());
        order.setStatus("in_progress");
        order.setPaymentStatus("unpaid");
        order.setRemark(dto.getRemark());
        order.setAmount(BigDecimal.ZERO);
        order.setDiscount(BigDecimal.ONE);
        order.setFinalAmount(BigDecimal.ZERO);
        order.setDuration(0);
        orderMapper.insert(order);

        room.setStatus("in_use");
        roomMapper.updateById(room);

        if (dto.getReservationId() != null) {
            Reservation reservation = reservationMapper.selectById(dto.getReservationId());
            if (reservation != null) {
                reservation.setStatus("completed");
                reservationMapper.updateById(reservation);
            }
        }

        fillOrderInfo(order, true);
        webSocketNotifyService.notifyRoomStatusChange(dto.getRoomId());
        webSocketNotifyService.notifyOrderUpdate(dto.getRoomId());
        return order;
    }

    @Override
    @Transactional
    public Order endOrder(Long id) {
        Order order = getRequiredOrder(id);
        if (!"in_progress".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setEndTime(LocalDateTime.now());
        Room room = roomMapper.selectById(order.getRoomId());
        User user = userMapper.selectById(order.getUserId());
        calculateAndSetAmounts(order, room, user, order.getEndTime());
        order.setStatus("pending_payment");
        orderMapper.updateById(order);

        Room room2 = roomMapper.selectById(order.getRoomId());
        room2.setStatus("available");
        roomMapper.updateById(room2);

        fillOrderInfo(order, true);
        webSocketNotifyService.notifyRoomStatusChange(order.getRoomId());
        webSocketNotifyService.notifyOrderUpdate(order.getRoomId());
        return order;
    }

    @Override
    @Transactional
    public void payOrder(Long id, Long userId, PayDTO dto) {
        Order order = getRequiredOrder(id);
        if (!"pending_payment".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确");
        }

        if (order.getFinalAmount() == null || order.getFinalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            Room room = roomMapper.selectById(order.getRoomId());
            User user = userMapper.selectById(order.getUserId());
            LocalDateTime endTime = order.getEndTime() != null ? order.getEndTime() : LocalDateTime.now();
            calculateAndSetAmounts(order, room, user, endTime);
            orderMapper.updateById(order);
        }

        if ("balance".equals(dto.getPaymentMethod())) {
            if (order.getUserId() == null) {
                throw new RuntimeException("该订单无关联用户，无法使用余额支付");
            }
            User user = userMapper.selectById(order.getUserId());
            if (user == null) {
                throw new RuntimeException("用户不存在，无法使用余额支付");
            }
            if (user.getBalance() == null || user.getBalance().compareTo(order.getFinalAmount()) < 0) {
                throw new RuntimeException("余额不足");
            }
            user.setBalance(user.getBalance().subtract(order.getFinalAmount()));
            int currentPoints = user.getPoints() != null ? user.getPoints() : 0;
            user.setPoints(currentPoints + order.getFinalAmount().intValue());
            userMapper.updateById(user);
        }

        order.setPaymentStatus("paid");
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setStatus("completed");
        orderMapper.updateById(order);
        webSocketNotifyService.notifyOrderUpdate(order.getRoomId());
    }

    @Override
    @Transactional
    public void cancelOrder(Long id) {
        Order order = getRequiredOrder(id);
        if ("completed".equals(order.getStatus()) || "paid".equals(order.getPaymentStatus())) {
            throw new RuntimeException("已完成或已支付的订单无法取消");
        }

        List<OrderItem> items = getOrderItemsInternal(order.getId());
        for (OrderItem item : items) {
            restoreProductStock(item.getProductId(), item.getQuantity(), "cancel_restore", order.getId(), "订单取消回补库存");
        }

        order.setStatus("cancelled");
        orderMapper.updateById(order);

        Room room = roomMapper.selectById(order.getRoomId());
        if (room != null) {
            room.setStatus("available");
            roomMapper.updateById(room);
        }

        webSocketNotifyService.notifyRoomStatusChange(order.getRoomId());
        webSocketNotifyService.notifyOrderUpdate(order.getRoomId());
    }

    @Override
    public Order getActiveOrderByRoom(Long roomId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getRoomId, roomId)
                .eq(Order::getStatus, "in_progress");
        Order order = orderMapper.selectOne(wrapper);
        if (order != null) {
            fillOrderInfo(order, true);
        }
        return order;
    }

    @Override
    public Order calculateOrderAmount(Long id) {
        Order order = getRequiredOrder(id);
        if (!"in_progress".equals(order.getStatus())) {
            fillOrderInfo(order, true);
            return order;
        }

        LocalDateTime now = LocalDateTime.now();
        Room room = roomMapper.selectById(order.getRoomId());
        User user = userMapper.selectById(order.getUserId());
        calculateAndSetAmounts(order, room, user, now);
        fillOrderInfo(order, true);
        return order;
    }

    @Override
    public List<OrderItem> getOrderItems(Long orderId) {
        return getOrderItemsInternal(orderId);
    }

    @Override
    @Transactional
    public Order addOrderItem(Long orderId, OrderItemDTO dto, Long currentUserId, String currentUserType) {
        Order order = getRequiredOrder(orderId);
        ensureCanManageOrder(order, currentUserId, currentUserType);
        ensureOrderEditable(order);

        Product product = getAvailableProduct(dto.getProductId());
        consumeProductStock(product, dto.getQuantity(), "sale", order.getId(), "订单商品下单");

        OrderItem item = findOrderItemByProduct(order.getId(), product.getId());
        if (item == null) {
            item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(dto.getQuantity());
            item.setAmount(product.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity())).setScale(2, RoundingMode.HALF_UP));
            orderItemMapper.insert(item);
        } else {
            int newQuantity = (item.getQuantity() != null ? item.getQuantity() : 0) + dto.getQuantity();
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(newQuantity);
            item.setAmount(product.getPrice().multiply(BigDecimal.valueOf(newQuantity)).setScale(2, RoundingMode.HALF_UP));
            orderItemMapper.updateById(item);
        }

        recalculateAndPersistOrder(order);
        fillOrderInfo(order, true);
        webSocketNotifyService.notifyOrderUpdate(order.getRoomId());
        return order;
    }

    @Override
    @Transactional
    public Order updateOrderItem(Long orderId, Long itemId, OrderItemDTO dto, Long currentUserId, String currentUserType) {
        Order order = getRequiredOrder(orderId);
        ensureCanManageOrder(order, currentUserId, currentUserType);
        ensureOrderEditable(order);

        OrderItem item = getRequiredOrderItem(orderId, itemId);
        int oldQuantity = item.getQuantity() != null ? item.getQuantity() : 0;
        int newQuantity = dto.getQuantity();
        int delta = newQuantity - oldQuantity;

        if (delta > 0) {
            Product product = getAvailableProduct(item.getProductId());
            consumeProductStock(product, delta, "sale_adjust", order.getId(), "订单商品数量增加");
            item.setUnitPrice(product.getPrice());
            item.setProductName(product.getName());
        } else if (delta < 0) {
            restoreProductStock(item.getProductId(), -delta, "sale_restore", order.getId(), "订单商品数量减少");
        }

        item.setQuantity(newQuantity);
        item.setAmount(item.getUnitPrice().multiply(BigDecimal.valueOf(newQuantity)).setScale(2, RoundingMode.HALF_UP));
        orderItemMapper.updateById(item);

        recalculateAndPersistOrder(order);
        fillOrderInfo(order, true);
        webSocketNotifyService.notifyOrderUpdate(order.getRoomId());
        return order;
    }

    @Override
    @Transactional
    public Order deleteOrderItem(Long orderId, Long itemId, Long currentUserId, String currentUserType) {
        Order order = getRequiredOrder(orderId);
        ensureCanManageOrder(order, currentUserId, currentUserType);
        ensureOrderEditable(order);

        OrderItem item = getRequiredOrderItem(orderId, itemId);
        restoreProductStock(item.getProductId(), item.getQuantity(), "sale_restore", order.getId(), "订单商品删除回补库存");
        orderItemMapper.deleteById(item.getId());

        recalculateAndPersistOrder(order);
        fillOrderInfo(order, true);
        webSocketNotifyService.notifyOrderUpdate(order.getRoomId());
        return order;
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "ORD" + timestamp + random;
    }

    private Order getRequiredOrder(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return order;
    }

    private OrderItem getRequiredOrderItem(Long orderId, Long itemId) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getId, itemId).eq(OrderItem::getOrderId, orderId);
        OrderItem item = orderItemMapper.selectOne(wrapper);
        if (item == null) {
            throw new RuntimeException("订单商品不存在");
        }
        return item;
    }

    private OrderItem findOrderItemByProduct(Long orderId, Long productId) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId).eq(OrderItem::getProductId, productId);
        return orderItemMapper.selectOne(wrapper);
    }

    private Product getAvailableProduct(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new RuntimeException("商品已下架，无法下单");
        }
        return product;
    }

    private void ensureCanManageOrder(Order order, Long currentUserId, String currentUserType) {
        if ("admin".equals(currentUserType)) {
            return;
        }
        if (!"user".equals(currentUserType) || order.getUserId() == null || !order.getUserId().equals(currentUserId)) {
            throw new RuntimeException("无权操作该订单");
        }
    }

    private void ensureOrderEditable(Order order) {
        if ("completed".equals(order.getStatus()) || "cancelled".equals(order.getStatus())
                || "paid".equals(order.getPaymentStatus())) {
            throw new RuntimeException("当前订单状态不可修改商品");
        }
        if (!"in_progress".equals(order.getStatus()) && !"pending_payment".equals(order.getStatus())) {
            throw new RuntimeException("当前订单状态不可修改商品");
        }
    }

    private void consumeProductStock(Product product, Integer quantity, String changeType, Long orderId, String remark) {
        int beforeStock = product.getStock() != null ? product.getStock() : 0;
        if (beforeStock < quantity) {
            throw new RuntimeException("商品库存不足");
        }
        int afterStock = beforeStock - quantity;
        product.setStock(afterStock);
        productMapper.updateById(product);
        recordStockLog(product.getId(), changeType, -quantity, beforeStock, afterStock, "order", orderId, remark);
    }

    private void restoreProductStock(Long productId, Integer quantity, String changeType, Long orderId, String remark) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return;
        }
        int beforeStock = product.getStock() != null ? product.getStock() : 0;
        int afterStock = beforeStock + quantity;
        product.setStock(afterStock);
        productMapper.updateById(product);
        recordStockLog(product.getId(), changeType, quantity, beforeStock, afterStock, "order", orderId, remark);
    }

    private void recordStockLog(Long productId, String changeType, Integer changeQuantity, Integer beforeStock,
                                Integer afterStock, String sourceType, Long sourceId, String remark) {
        ProductStockLog log = new ProductStockLog();
        log.setProductId(productId);
        log.setChangeType(changeType);
        log.setChangeQuantity(changeQuantity);
        log.setBeforeStock(beforeStock);
        log.setAfterStock(afterStock);
        log.setSourceType(sourceType);
        log.setSourceId(sourceId);
        log.setRemark(remark);
        productStockLogMapper.insert(log);
    }

    private void recalculateAndPersistOrder(Order order) {
        Room room = roomMapper.selectById(order.getRoomId());
        User user = userMapper.selectById(order.getUserId());
        LocalDateTime endTime = "pending_payment".equals(order.getStatus())
                ? (order.getEndTime() != null ? order.getEndTime() : LocalDateTime.now())
                : LocalDateTime.now();
        calculateAndSetAmounts(order, room, user, endTime);
        orderMapper.updateById(order);
    }

    private void fillOrderInfo(Order order, boolean includeItems) {
        if (order.getUserId() != null) {
            order.setUser(userMapper.selectById(order.getUserId()));
        }
        if (order.getRoomId() != null) {
            order.setRoom(roomMapper.selectById(order.getRoomId()));
        }
        order.setGoodsAmount(getGoodsAmount(order.getId()));
        if (includeItems) {
            order.setItems(getOrderItemsInternal(order.getId()));
        }
    }

    private BigDecimal getGoodsAmount(Long orderId) {
        List<OrderItem> items = getOrderItemsInternal(orderId);
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            if (item.getAmount() != null) {
                total = total.add(item.getAmount());
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private List<OrderItem> getOrderItemsInternal(Long orderId) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId).orderByDesc(OrderItem::getCreatedAt);
        List<OrderItem> items = orderItemMapper.selectList(wrapper);
        for (OrderItem item : items) {
            if (item.getProductId() != null) {
                item.setProduct(productMapper.selectById(item.getProductId()));
            }
        }
        return items;
    }

    /**
     * 计算并写入订单：duration/amount/discount/finalAmount
     * 计费规则：按小时计费，不足一小时按一小时算；不足 1 分钟也按 1 小时算。
     * 商品费用不参与会员折扣。
     */
    private void calculateAndSetAmounts(Order order, Room room, User user, LocalDateTime endTime) {
        if (order == null || order.getStartTime() == null || endTime == null || room == null) {
            return;
        }

        Duration duration = Duration.between(order.getStartTime(), endTime);
        int minutes = (int) duration.toMinutes();
        minutes = Math.max(1, minutes);
        order.setDuration(minutes);

        BigDecimal hourlyRate = room.getHourlyRate() != null ? room.getHourlyRate() : BigDecimal.ZERO;
        int hours = Math.max(1, (minutes + 59) / 60);
        BigDecimal roomAmount = hourlyRate.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
        order.setAmount(roomAmount);

        BigDecimal discount = BigDecimal.ONE;
        if (user != null && user.getMemberLevelId() != null) {
            MemberLevel level = memberLevelMapper.selectById(user.getMemberLevelId());
            if (level != null && level.getDiscount() != null) {
                discount = level.getDiscount();
            }
        }
        order.setDiscount(discount);

        BigDecimal goodsAmount = getGoodsAmount(order.getId());
        order.setGoodsAmount(goodsAmount);
        BigDecimal discountedRoomAmount = roomAmount.multiply(discount).setScale(2, RoundingMode.HALF_UP);
        BigDecimal finalAmount = discountedRoomAmount.add(goodsAmount).setScale(2, RoundingMode.HALF_UP);
        order.setFinalAmount(finalAmount);
    }
}
