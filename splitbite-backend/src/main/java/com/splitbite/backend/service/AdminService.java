package com.splitbite.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.splitbite.backend.common.BusinessException;
import com.splitbite.backend.dto.AdminUpdateEnabledRequest;
import com.splitbite.backend.dto.AdminUpdateRoleRequest;
import com.splitbite.backend.entity.BillResult;
import com.splitbite.backend.entity.ItemAssignment;
import com.splitbite.backend.entity.OcrTask;
import com.splitbite.backend.entity.OrderItem;
import com.splitbite.backend.entity.OrderRecord;
import com.splitbite.backend.entity.Participant;
import com.splitbite.backend.entity.User;
import com.splitbite.backend.mapper.BillResultMapper;
import com.splitbite.backend.mapper.ItemAssignmentMapper;
import com.splitbite.backend.mapper.OcrTaskMapper;
import com.splitbite.backend.mapper.OrderItemMapper;
import com.splitbite.backend.mapper.OrderRecordMapper;
import com.splitbite.backend.mapper.ParticipantMapper;
import com.splitbite.backend.mapper.UserMapper;
import com.splitbite.backend.vo.AdminDashboardVO;
import com.splitbite.backend.vo.AdminOcrTaskVO;
import com.splitbite.backend.vo.AdminOrderVO;
import com.splitbite.backend.vo.AdminUserVO;
import com.splitbite.backend.vo.AssignmentVO;
import com.splitbite.backend.vo.OrderDetailVO;
import com.splitbite.backend.vo.OrderItemVO;
import com.splitbite.backend.vo.ParticipantVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminService {
    private final UserMapper userMapper;
    private final OrderRecordMapper orderRecordMapper;
    private final OrderItemMapper orderItemMapper;
    private final ParticipantMapper participantMapper;
    private final ItemAssignmentMapper assignmentMapper;
    private final BillResultMapper billResultMapper;
    private final OcrTaskMapper ocrTaskMapper;

    public AdminService(UserMapper userMapper,
                        OrderRecordMapper orderRecordMapper,
                        OrderItemMapper orderItemMapper,
                        ParticipantMapper participantMapper,
                        ItemAssignmentMapper assignmentMapper,
                        BillResultMapper billResultMapper,
                        OcrTaskMapper ocrTaskMapper) {
        this.userMapper = userMapper;
        this.orderRecordMapper = orderRecordMapper;
        this.orderItemMapper = orderItemMapper;
        this.participantMapper = participantMapper;
        this.assignmentMapper = assignmentMapper;
        this.billResultMapper = billResultMapper;
        this.ocrTaskMapper = ocrTaskMapper;
    }

    public AdminDashboardVO dashboard() {
        List<OrderRecord> orders = orderRecordMapper.selectList(null);
        BigDecimal actualPayTotal = orders.stream()
                .map(OrderRecord::getActualPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new AdminDashboardVO(
                userMapper.selectCount(null),
                userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getEnabled, true)),
                (long) orders.size(),
                ocrTaskMapper.selectCount(new LambdaQueryWrapper<OcrTask>().eq(OcrTask::getTaskStatus, "SUCCESS")),
                ocrTaskMapper.selectCount(new LambdaQueryWrapper<OcrTask>().eq(OcrTask::getTaskStatus, "FAILED")),
                billResultMapper.selectCount(null),
                actualPayTotal
        );
    }

    public List<AdminUserVO> listUsers(String keyword, String role, Boolean enabled) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(User::getUsername, keyword).or().like(User::getNickname, keyword));
        }
        if (role != null && !role.isBlank()) {
            wrapper.eq(User::getRole, role);
        }
        if (enabled != null) {
            wrapper.eq(User::getEnabled, enabled);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        return userMapper.selectList(wrapper).stream().map(this::toUserVO).toList();
    }

    public AdminUserVO updateRole(Long id, AdminUpdateRoleRequest request) {
        String role = request.role().trim().toUpperCase();
        if (!Set.of("USER", "ADMIN").contains(role)) {
            throw new BusinessException("Role must be USER or ADMIN");
        }
        User user = requireUser(id);
        user.setRole(role);
        userMapper.updateById(user);
        return toUserVO(user);
    }

    public AdminUserVO updateEnabled(Long id, AdminUpdateEnabledRequest request) {
        User user = requireUser(id);
        user.setEnabled(request.enabled());
        userMapper.updateById(user);
        return toUserVO(user);
    }

    public List<AdminOrderVO> listOrders(String keyword, String status, Long userId) {
        LambdaQueryWrapper<OrderRecord> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            wrapper.eq(OrderRecord::getStatus, status);
        }
        if (userId != null) {
            wrapper.eq(OrderRecord::getUserId, userId);
        }
        wrapper.orderByDesc(OrderRecord::getCreatedAt);
        Map<Long, User> userMap = loadUserMap();
        return orderRecordMapper.selectList(wrapper).stream()
                .map(order -> toOrderVO(order, userMap.get(order.getUserId())))
                .filter(order -> keyword == null || keyword.isBlank()
                        || contains(order.storeName(), keyword)
                        || contains(order.username(), keyword)
                        || contains(order.nickname(), keyword))
                .toList();
    }

    public OrderDetailVO orderDetail(Long orderId) {
        OrderRecord order = orderRecordMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("Order not found");
        }
        List<OrderItemVO> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId))
                .stream()
                .map(item -> new OrderItemVO(item.getId(), item.getItemName(), item.getUnitPrice(), item.getQuantity(), item.getItemAmount()))
                .toList();
        List<ParticipantVO> participants = participantMapper.selectList(new LambdaQueryWrapper<Participant>().eq(Participant::getOrderId, orderId))
                .stream()
                .map(p -> new ParticipantVO(p.getId(), p.getName()))
                .toList();
        List<AssignmentVO> assignments = assignmentMapper.selectList(new LambdaQueryWrapper<ItemAssignment>().eq(ItemAssignment::getOrderId, orderId))
                .stream()
                .map(a -> new AssignmentVO(a.getId(), a.getItemId(), a.getParticipantId(), a.getAssignedQuantity(), a.getAssignedAmount()))
                .toList();
        return new OrderDetailVO(order.getId(), order.getStoreName(), order.getRawImageUrl(), order.getOcrText(),
                order.getTotalFoodAmount(), order.getDiscountAmount(), order.getDeliveryFee(), order.getPackageFee(),
                order.getActualPayAmount(), order.getStatus(), order.getCreatedAt(), items, participants, assignments);
    }

    public List<AdminOcrTaskVO> listOcrTasks(String status, Long orderId) {
        LambdaQueryWrapper<OcrTask> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            wrapper.eq(OcrTask::getTaskStatus, status);
        }
        if (orderId != null) {
            wrapper.eq(OcrTask::getOrderId, orderId);
        }
        wrapper.orderByDesc(OcrTask::getCreatedAt);
        Map<Long, OrderRecord> orderMap = orderRecordMapper.selectList(null).stream()
                .collect(Collectors.toMap(OrderRecord::getId, order -> order, (a, b) -> a));
        return ocrTaskMapper.selectList(wrapper).stream()
                .map(task -> {
                    OrderRecord order = orderMap.get(task.getOrderId());
                    return new AdminOcrTaskVO(task.getId(), task.getOrderId(),
                            order == null ? "" : order.getStoreName(),
                            task.getTaskStatus(), task.getErrorMessage(), task.getCreatedAt(), task.getUpdatedAt());
                })
                .toList();
    }

    private User requireUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("User not found");
        }
        return user;
    }

    private AdminUserVO toUserVO(User user) {
        return new AdminUserVO(user.getId(), user.getUsername(), user.getNickname(),
                user.getRole(), user.getEnabled(), user.getCreatedAt());
    }

    private AdminOrderVO toOrderVO(OrderRecord order, User user) {
        return new AdminOrderVO(order.getId(), order.getUserId(),
                user == null ? "" : user.getUsername(),
                user == null ? "" : user.getNickname(),
                order.getStoreName(), order.getTotalFoodAmount(), order.getDiscountAmount(),
                order.getDeliveryFee(), order.getPackageFee(), order.getActualPayAmount(),
                order.getStatus(), order.getCreatedAt());
    }

    private Map<Long, User> loadUserMap() {
        Map<Long, User> map = new HashMap<>();
        userMapper.selectList(null).forEach(user -> map.put(user.getId(), user));
        return map;
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword.toLowerCase());
    }
}
