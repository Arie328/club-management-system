package com.mana.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mana.club.dto.ApiResponse;
import com.mana.club.entity.Finance;
import com.mana.club.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/finances")
@RequiredArgsConstructor
public class FinanceController {
    
    private final FinanceService financeService;
    
    @GetMapping
    public ApiResponse<Page<Map<String, Object>>> getFinanceList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long clubId,
            @RequestParam(required = false) String type
    ) {
        return ApiResponse.success(financeService.getFinanceList(page, size, status, clubId, type));
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getFinanceDetail(@PathVariable Long id) {
        return ApiResponse.success(financeService.getFinanceDetail(id));
    }
    
    @PostMapping
    public ApiResponse<Finance> createFinance(@RequestBody Finance finance) {
        return ApiResponse.success(financeService.createFinance(finance));
    }
    
    @PutMapping("/{id}/approve")
    public ApiResponse<Finance> approveFinance(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String rejectReason,
            @RequestParam String approverId
    ) {
        return ApiResponse.success(financeService.approveFinance(id, status, rejectReason, approverId));
    }
}
