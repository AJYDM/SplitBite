package com.splitbite.backend.controller;

import com.splitbite.backend.common.ApiResponse;
import com.splitbite.backend.dto.AdminUpdateEnabledRequest;
import com.splitbite.backend.dto.AdminUpdateRoleRequest;
import com.splitbite.backend.service.AdminService;
import com.splitbite.backend.vo.AdminDashboardVO;
import com.splitbite.backend.vo.AdminOcrTaskVO;
import com.splitbite.backend.vo.AdminOrderVO;
import com.splitbite.backend.vo.AdminUserVO;
import com.splitbite.backend.vo.OrderDetailVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<AdminDashboardVO> dashboard() {
        return ApiResponse.ok(adminService.dashboard());
    }

    @GetMapping("/users")
    public ApiResponse<List<AdminUserVO>> users(@RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String role,
                                                @RequestParam(required = false) Boolean enabled) {
        return ApiResponse.ok(adminService.listUsers(keyword, role, enabled));
    }

    @PutMapping("/users/{id}/role")
    public ApiResponse<AdminUserVO> updateRole(@PathVariable Long id, @Valid @RequestBody AdminUpdateRoleRequest request) {
        return ApiResponse.ok(adminService.updateRole(id, request));
    }

    @PutMapping("/users/{id}/enabled")
    public ApiResponse<AdminUserVO> updateEnabled(@PathVariable Long id, @Valid @RequestBody AdminUpdateEnabledRequest request) {
        return ApiResponse.ok(adminService.updateEnabled(id, request));
    }

    @GetMapping("/orders")
    public ApiResponse<List<AdminOrderVO>> orders(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(required = false) Long userId) {
        return ApiResponse.ok(adminService.listOrders(keyword, status, userId));
    }

    @GetMapping("/orders/{id}")
    public ApiResponse<OrderDetailVO> orderDetail(@PathVariable Long id) {
        return ApiResponse.ok(adminService.orderDetail(id));
    }

    @GetMapping("/ocr-tasks")
    public ApiResponse<List<AdminOcrTaskVO>> ocrTasks(@RequestParam(required = false) String status,
                                                      @RequestParam(required = false) Long orderId) {
        return ApiResponse.ok(adminService.listOcrTasks(status, orderId));
    }
}
