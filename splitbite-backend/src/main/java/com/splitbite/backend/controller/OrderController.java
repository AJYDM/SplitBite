package com.splitbite.backend.controller;

import com.splitbite.backend.common.ApiResponse;
import com.splitbite.backend.dto.AssignmentRequest;
import com.splitbite.backend.dto.OrderUpdateRequest;
import com.splitbite.backend.dto.ParticipantRequest;
import com.splitbite.backend.service.BillCalculateService;
import com.splitbite.backend.service.OrderService;
import com.splitbite.backend.vo.AssignmentVO;
import com.splitbite.backend.vo.BillResultVO;
import com.splitbite.backend.vo.OrderDetailVO;
import com.splitbite.backend.vo.ParticipantVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final BillCalculateService billCalculateService;

    public OrderController(OrderService orderService, BillCalculateService billCalculateService) {
        this.orderService = orderService;
        this.billCalculateService = billCalculateService;
    }

    @PostMapping("/upload")
    public ApiResponse<OrderDetailVO> upload(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(orderService.uploadAndParse(file));
    }

    @GetMapping
    public ApiResponse<List<OrderDetailVO>> list() {
        return ApiResponse.ok(orderService.listMine());
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.ok(orderService.detail(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<OrderDetailVO> update(@PathVariable Long id, @Valid @RequestBody OrderUpdateRequest request) {
        return ApiResponse.ok(orderService.updateOrder(id, request));
    }

    @PutMapping("/{id}/items")
    public ApiResponse<OrderDetailVO> updateItems(@PathVariable Long id, @Valid @RequestBody OrderUpdateRequest request) {
        return ApiResponse.ok(orderService.updateOrder(id, request));
    }

    @PostMapping("/{id}/participants")
    public ApiResponse<ParticipantVO> addParticipant(@PathVariable Long id, @Valid @RequestBody ParticipantRequest request) {
        return ApiResponse.ok(orderService.addParticipant(id, request));
    }

    @DeleteMapping("/{id}/participants/{participantId}")
    public ApiResponse<Void> deleteParticipant(@PathVariable Long id, @PathVariable Long participantId) {
        orderService.deleteParticipant(id, participantId);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/assignments")
    public ApiResponse<List<AssignmentVO>> saveAssignments(@PathVariable Long id, @Valid @RequestBody AssignmentRequest request) {
        return ApiResponse.ok(orderService.saveAssignments(id, request));
    }

    @PostMapping("/{id}/calculate")
    public ApiResponse<List<BillResultVO>> calculate(@PathVariable Long id) {
        return ApiResponse.ok(billCalculateService.calculate(id));
    }

    @GetMapping("/{id}/bills")
    public ApiResponse<List<BillResultVO>> bills(@PathVariable Long id) {
        return ApiResponse.ok(billCalculateService.listBills(id));
    }
}
