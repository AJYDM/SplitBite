package com.splitbite.backend.service;

import com.splitbite.backend.entity.BillResult;
import com.splitbite.backend.entity.OrderRecord;
import com.splitbite.backend.entity.Participant;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillCalculateServiceTest {
    @Test
    void calculateBillsSharesDiscountAndFixesRoundingDiff() {
        BillCalculateService service = new BillCalculateService(null, null, null, null);
        OrderRecord order = new OrderRecord();
        order.setId(1L);
        order.setDiscountAmount(new BigDecimal("8.00"));
        order.setDeliveryFee(new BigDecimal("4.00"));
        order.setPackageFee(new BigDecimal("3.00"));
        order.setActualPayAmount(new BigDecimal("51.00"));

        Participant a = participant(1L, "小王");
        Participant b = participant(2L, "小李");
        List<BillResult> bills = service.calculateBills(order, List.of(a, b), Map.of(
                1L, new BigDecimal("30.00"),
                2L, new BigDecimal("22.00")
        ));

        BigDecimal total = bills.stream().map(BillResult::getPayableAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(new BigDecimal("51.00"), total);
        assertEquals(new BigDecimal("28.88"), bills.get(0).getPayableAmount());
        assertEquals(new BigDecimal("22.12"), bills.get(1).getPayableAmount());
    }

    private Participant participant(Long id, String name) {
        Participant participant = new Participant();
        participant.setId(id);
        participant.setName(name);
        return participant;
    }
}
