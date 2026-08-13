package com.mana.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mana.club.entity.Finance;

import java.util.Map;

public interface FinanceService extends IService<Finance> {
    Page<Map<String, Object>> getFinanceList(int page, int size, String status, Long clubId, String type);
    Map<String, Object> getFinanceDetail(Long financeId);
    Finance createFinance(Finance finance);
    Finance approveFinance(Long financeId, String status, String rejectReason, String approverId);
}
