package com.example.focusflow.controller;

import com.example.focusflow.model.User;
import com.example.focusflow.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize; // Nếu có bật bảo mật theo method
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;

    // Yêu cầu quyền ROLE_ADMIN để truy cập (có thể cấu hình trong SecurityConfig hoặc @PreAuthorize)
    // @PreAuthorize("hasRole('ADMIN')")
    
    // GET /api/admin/users -> Xem toàn bộ người dùng 
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // GET /api/admin/stats -> Thống kê chung của hệ thống
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        return ResponseEntity.ok(adminService.getGlobalStats());
    }
}
