package com.splitbite.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.splitbite.backend.common.BusinessException;
import com.splitbite.backend.dto.AssignmentDTO;
import com.splitbite.backend.dto.AssignmentRequest;
import com.splitbite.backend.dto.OrderUpdateRequest;
import com.splitbite.backend.dto.ParsedItemDTO;
import com.splitbite.backend.dto.ParsedOrderDTO;
import com.splitbite.backend.dto.ParticipantRequest;
import com.splitbite.backend.entity.ItemAssignment;
import com.splitbite.backend.entity.OcrTask;
import com.splitbite.backend.entity.OrderItem;
import com.splitbite.backend.entity.OrderRecord;
import com.splitbite.backend.entity.Participant;
import com.splitbite.backend.mapper.ItemAssignmentMapper;
import com.splitbite.backend.mapper.OcrTaskMapper;
import com.splitbite.backend.mapper.OrderItemMapper;
import com.splitbite.backend.mapper.OrderRecordMapper;
import com.splitbite.backend.mapper.ParticipantMapper;
import com.splitbite.backend.vo.AssignmentVO;
import com.splitbite.backend.vo.OcrTaskVO;
import com.splitbite.backend.vo.OrderDetailVO;
import com.splitbite.backend.vo.OrderItemVO;
import com.splitbite.backend.vo.ParticipantVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    private final OrderRecordMapper orderRecordMapper;
    private final OrderItemMapper orderItemMapper;
    private final ParticipantMapper participantMapper;
    private final ItemAssignmentMapper assignmentMapper;
    private final OcrTaskMapper ocrTaskMapper;
    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final OcrService ocrService;
    private final OrderParseService orderParseService;

    public OrderService(OrderRecordMapper orderRecordMapper,
                        OrderItemMapper orderItemMapper,
                        ParticipantMapper participantMapper,
                        ItemAssignmentMapper assignmentMapper,
                        OcrTaskMapper ocrTaskMapper,
                        UserService userService,
                        FileStorageService fileStorageService,
                        OcrService ocrService,
                        OrderParseService orderParseService) {
        this.orderRecordMapper = orderRecordMapper;
        this.orderItemMapper = orderItemMapper;
        this.participantMapper = participantMapper;
        this.assignmentMapper = assignmentMapper;
        this.ocrTaskMapper = ocrTaskMapper;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
        this.ocrService = ocrService;
        this.orderParseService = orderParseService;
    }

    @Transactional
    public OrderDetailVO uploadAndParse(MultipartFile file) {
        String imageUrl = fileStorageService.store(file);
        OrderRecord order = new OrderRecord();
        order.setUserId(userService.currentUser().getId());
        order.setRawImageUrl(imageUrl);
        order.setStoreName("");
        order.setOcrText("");
        order.setTotalFoodAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setDeliveryFee(BigDecimal.ZERO);
        order.setPackageFee(BigDecimal.ZERO);
        order.setActualPayAmount(BigDecimal.ZERO);
        order.setStatus("RECOGNIZING");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderRecordMapper.insert(order);

        OcrTask task = new OcrTask();
        task.setOrderId(order.getId());
        task.setTaskStatus("RUNNING");
        task.setErrorMessage("");
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        ocrTaskMapper.insert(task);

        try {
            String ocrText = ocrService.recognize(imageUrl);
            ParsedOrderDTO parsed = orderParseService.parse(ocrText);
            applyParsedOrder(order, parsed, ocrText, "NEED_REVIEW");
            task.setTaskStatus("SUCCESS");
            task.setUpdatedAt(LocalDateTime.now());
            ocrTaskMapper.updateById(task);
        } catch (Exception ex) {
            order.setStatus("NEED_REVIEW");
            order.setUpdatedAt(LocalDateTime.now());
            orderRecordMapper.updateById(order);
            task.setTaskStatus("FAILED");
            task.setErrorMessage(ex.getMessage());
            task.setUpdatedAt(LocalDateTime.now());
            ocrTaskMapper.updateById(task);
        }
        return detail(order.getId());
    }

    public List<OrderDetailVO> listMine() {
        Long userId = userService.currentUser().getId();
        return orderRecordMapper.selectList(new LambdaQueryWrapper<OrderRecord>()
                        .eq(OrderRecord::getUserId, userId)
                        .orderByDesc(OrderRecord::getCreatedAt))
                .stream()
                .map(order -> detail(order.getId()))
                .toList();
    }

    public OrderDetailVO detail(Long orderId) {
        OrderRecord order = requireOwnedOrder(orderId);
        List<OrderItemVO> items = orderItemMapper.selectList(byOrderItem(orderId)).stream()
                .map(item -> new OrderItemVO(item.getId(), item.getItemName(), item.getUnitPrice(), item.getQuantity(), item.getItemAmount()))
                .toList();
        List<ParticipantVO> participants = participantMapper.selectList(byParticipant(orderId)).stream()
                .map(participant -> new ParticipantVO(participant.getId(), participant.getName()))
                .toList();
        List<AssignmentVO> assignments = assignmentMapper.selectList(byAssignment(orderId)).stream()
                .map(a -> new AssignmentVO(a.getId(), a.getItemId(), a.getParticipantId(), a.getAssignedQuantity(), a.getAssignedAmount()))
                .toList();
        return new OrderDetailVO(order.getId(), order.getStoreName(), order.getRawImageUrl(), order.getOcrText(),
                order.getTotalFoodAmount(), order.getDiscountAmount(), order.getDeliveryFee(), order.getPackageFee(),
                order.getActualPayAmount(), order.getStatus(), order.getCreatedAt(), items, participants, assignments);
    }

    @Transactional
    public OrderDetailVO updateOrder(Long orderId, OrderUpdateRequest request) {
        OrderRecord order = requireOwnedOrder(orderId);
        ParsedOrderDTO parsed = new ParsedOrderDTO(request.storeName(), request.items(), request.totalFoodAmount(),
                request.discountAmount(), request.deliveryFee(), request.packageFee(), request.actualPayAmount());
        applyParsedOrder(order, parsed, order.getOcrText(), "CONFIRMED");
        assignmentMapper.delete(byAssignment(orderId));
        return detail(orderId);
    }

    public ParticipantVO addParticipant(Long orderId, ParticipantRequest request) {
        requireOwnedOrder(orderId);
        Participant participant = new Participant();
        participant.setOrderId(orderId);
        participant.setName(request.name());
        participantMapper.insert(participant);
        return new ParticipantVO(participant.getId(), participant.getName());
    }

    @Transactional
    public void deleteParticipant(Long orderId, Long participantId) {
        requireOwnedOrder(orderId);
        assignmentMapper.delete(new LambdaQueryWrapper<ItemAssignment>()
                .eq(ItemAssignment::getOrderId, orderId)
                .eq(ItemAssignment::getParticipantId, participantId));
        participantMapper.delete(new LambdaQueryWrapper<Participant>()
                .eq(Participant::getOrderId, orderId)
                .eq(Participant::getId, participantId));
    }

    @Transactional
    public List<AssignmentVO> saveAssignments(Long orderId, AssignmentRequest request) {
        requireOwnedOrder(orderId);
        assignmentMapper.delete(byAssignment(orderId));
        for (AssignmentDTO dto : request.assignments()) {
            ItemAssignment assignment = new ItemAssignment();
            assignment.setOrderId(orderId);
            assignment.setItemId(dto.itemId());
            assignment.setParticipantId(dto.participantId());
            assignment.setAssignedQuantity(dto.assignedQuantity());
            assignment.setAssignedAmount(dto.assignedAmount());
            assignmentMapper.insert(assignment);
        }
        return assignmentMapper.selectList(byAssignment(orderId)).stream()
                .map(a -> new AssignmentVO(a.getId(), a.getItemId(), a.getParticipantId(), a.getAssignedQuantity(), a.getAssignedAmount()))
                .toList();
    }

    public OcrTaskVO getTask(Long taskId) {
        OcrTask task = ocrTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("OCR 任务不存在");
        }
        requireOwnedOrder(task.getOrderId());
        return new OcrTaskVO(task.getId(), task.getOrderId(), task.getTaskStatus(), task.getErrorMessage());
    }

    public OrderRecord requireOwnedOrder(Long orderId) {
        OrderRecord order = orderRecordMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userService.currentUser().getId())) {
            throw new BusinessException("无权访问该订单");
        }
        return order;
    }

    private void applyParsedOrder(OrderRecord order, ParsedOrderDTO parsed, String ocrText, String status) {
        order.setStoreName(parsed.storeName());
        order.setOcrText(ocrText);
        order.setTotalFoodAmount(parsed.totalFoodAmount());
        order.setDiscountAmount(parsed.discountAmount());
        order.setDeliveryFee(parsed.deliveryFee());
        order.setPackageFee(parsed.packageFee());
        order.setActualPayAmount(parsed.actualPayAmount());
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        orderRecordMapper.updateById(order);

        orderItemMapper.delete(byOrderItem(order.getId()));
        for (ParsedItemDTO itemDTO : parsed.items()) {
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setItemName(itemDTO.itemName());
            item.setUnitPrice(itemDTO.unitPrice());
            item.setQuantity(itemDTO.quantity());
            item.setItemAmount(itemDTO.itemAmount());
            orderItemMapper.insert(item);
        }
    }

    private LambdaQueryWrapper<OrderItem> byOrderItem(Long orderId) {
        return new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId);
    }

    private LambdaQueryWrapper<Participant> byParticipant(Long orderId) {
        return new LambdaQueryWrapper<Participant>().eq(Participant::getOrderId, orderId);
    }

    private LambdaQueryWrapper<ItemAssignment> byAssignment(Long orderId) {
        return new LambdaQueryWrapper<ItemAssignment>().eq(ItemAssignment::getOrderId, orderId);
    }
}
