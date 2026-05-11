package com.splitbite.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.splitbite.backend.common.BusinessException;
import com.splitbite.backend.entity.BillResult;
import com.splitbite.backend.entity.ItemAssignment;
import com.splitbite.backend.entity.OrderRecord;
import com.splitbite.backend.entity.Participant;
import com.splitbite.backend.mapper.BillResultMapper;
import com.splitbite.backend.mapper.ItemAssignmentMapper;
import com.splitbite.backend.mapper.ParticipantMapper;
import com.splitbite.backend.vo.BillResultVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BillCalculateService {
    private final OrderService orderService;
    private final ParticipantMapper participantMapper;
    private final ItemAssignmentMapper assignmentMapper;
    private final BillResultMapper billResultMapper;

    public BillCalculateService(OrderService orderService,
                                ParticipantMapper participantMapper,
                                ItemAssignmentMapper assignmentMapper,
                                BillResultMapper billResultMapper) {
        this.orderService = orderService;
        this.participantMapper = participantMapper;
        this.assignmentMapper = assignmentMapper;
        this.billResultMapper = billResultMapper;
    }

    @Transactional
    public List<BillResultVO> calculate(Long orderId) {
        OrderRecord order = orderService.requireOwnedOrder(orderId);
        List<Participant> participants = participantMapper.selectList(new LambdaQueryWrapper<Participant>()
                .eq(Participant::getOrderId, orderId));
        if (participants.isEmpty()) {
            throw new BusinessException("请先添加参与人");
        }
        Map<Long, BigDecimal> foodMap = new HashMap<>();
        assignmentMapper.selectList(new LambdaQueryWrapper<ItemAssignment>().eq(ItemAssignment::getOrderId, orderId))
                .forEach(a -> foodMap.merge(a.getParticipantId(), a.getAssignedAmount(), BigDecimal::add));
        if (foodMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("请先分配菜品金额");
        }

        billResultMapper.delete(new LambdaQueryWrapper<BillResult>().eq(BillResult::getOrderId, orderId));
        List<BillResult> bills = calculateBills(order, participants, foodMap);
        bills.forEach(billResultMapper::insert);
        return listBills(orderId);
    }

    public List<BillResultVO> listBills(Long orderId) {
        orderService.requireOwnedOrder(orderId);
        Map<Long, String> nameMap = participantMapper.selectList(new LambdaQueryWrapper<Participant>()
                        .eq(Participant::getOrderId, orderId))
                .stream()
                .collect(HashMap::new, (map, p) -> map.put(p.getId(), p.getName()), HashMap::putAll);
        return billResultMapper.selectList(new LambdaQueryWrapper<BillResult>().eq(BillResult::getOrderId, orderId))
                .stream()
                .map(bill -> new BillResultVO(bill.getId(), bill.getParticipantId(), nameMap.get(bill.getParticipantId()),
                        bill.getFoodAmount(), bill.getDiscountShare(), bill.getDeliveryShare(), bill.getPackageShare(),
                        bill.getPayableAmount(), bill.getCopyText()))
                .toList();
    }

    public List<BillResult> calculateBills(OrderRecord order, List<Participant> participants, Map<Long, BigDecimal> foodMap) {
        BigDecimal totalFood = foodMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalFood.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("菜品总金额必须大于0");
        }
        BigDecimal count = BigDecimal.valueOf(participants.size());
        List<BillResult> bills = participants.stream().map(participant -> {
            BigDecimal food = money(foodMap.getOrDefault(participant.getId(), BigDecimal.ZERO));
            BigDecimal discount = money(order.getDiscountAmount().multiply(food).divide(totalFood, 8, RoundingMode.HALF_UP));
            BigDecimal delivery = money(order.getDeliveryFee().divide(count, 8, RoundingMode.HALF_UP));
            BigDecimal pack = money(order.getPackageFee().divide(count, 8, RoundingMode.HALF_UP));
            BigDecimal payable = money(food.subtract(discount).add(delivery).add(pack));

            BillResult bill = new BillResult();
            bill.setOrderId(order.getId());
            bill.setParticipantId(participant.getId());
            bill.setFoodAmount(food);
            bill.setDiscountShare(discount);
            bill.setDeliveryShare(delivery);
            bill.setPackageShare(pack);
            bill.setPayableAmount(payable);
            bill.setCreatedAt(LocalDateTime.now());
            return bill;
        }).toList();

        fixRoundingDiff(order.getActualPayAmount(), bills);
        for (BillResult bill : bills) {
            String name = participants.stream()
                    .filter(p -> p.getId().equals(bill.getParticipantId()))
                    .findFirst()
                    .map(Participant::getName)
                    .orElse("同学");
            bill.setCopyText(name + "：菜品" + bill.getFoodAmount() + "元，优惠-" + bill.getDiscountShare()
                    + "元，配送费" + bill.getDeliveryShare() + "元，包装费" + bill.getPackageShare()
                    + "元，应付 " + bill.getPayableAmount() + " 元。");
        }
        return bills;
    }

    private void fixRoundingDiff(BigDecimal actualPayAmount, List<BillResult> bills) {
        BigDecimal sum = bills.stream().map(BillResult::getPayableAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal diff = money(actualPayAmount.subtract(sum));
        if (diff.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        BillResult target = bills.stream()
                .max(Comparator.comparing(BillResult::getFoodAmount))
                .orElseThrow();
        target.setPayableAmount(money(target.getPayableAmount().add(diff)));
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
