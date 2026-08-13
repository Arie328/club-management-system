package com.mana.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mana.club.entity.Finance;
import com.mana.club.mapper.FinanceMapper;
import com.mana.club.service.FinanceService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class FinanceServiceImpl extends ServiceImpl<FinanceMapper, Finance> implements FinanceService {
    
    @Override
    public Page<Map<String, Object>> getFinanceList(int page, int size, String status, Long clubId, String type) {
        Page<Finance> pageParam = new Page<>(page, size);
        pageParam.setSearchCount(true);
        LambdaQueryWrapper<Finance> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Finance::getStatus, status);
        }
        if (clubId != null) {
            wrapper.eq(Finance::getClubId, clubId);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Finance::getType, type);
        }
        wrapper.orderByDesc(Finance::getCreateTime);
        
        Page<Finance> financePage = this.page(pageParam, wrapper);
        
        Page<Map<String, Object>> resultPage = new Page<>();
        resultPage.setCurrent(financePage.getCurrent());
        resultPage.setSize(financePage.getSize());
        resultPage.setTotal(financePage.getTotal());
        resultPage.setPages(financePage.getPages());
        resultPage.setRecords(financePage.getRecords().stream().map(this::convertToMap).toList());
        return resultPage;
    }
    
    @Override
    public Map<String, Object> getFinanceDetail(Long financeId) {
        Finance finance = this.getById(financeId);
        if (finance == null) {
            throw new RuntimeException("经费记录不存在");
        }
        return convertToMap(finance);
    }
    
    @Override
    public Finance createFinance(Finance finance) {
        finance.setStatus("PENDING");
        this.save(finance);
        return finance;
    }
    
    @Override
    public Finance approveFinance(Long financeId, String status, String rejectReason, String approverId) {
        Finance finance = this.getById(financeId);
        if (finance == null) {
            throw new RuntimeException("经费记录不存在");
        }
        finance.setStatus(status);
        finance.setApproverId(approverId);
        if ("REJECTED".equals(status)) {
            finance.setRejectReason(rejectReason);
        } else {
            finance.setRejectReason(null);
        }
        this.updateById(finance);
        return this.getById(financeId);
    }
    
    private Map<String, Object> convertToMap(Finance finance) {
        Map<String, Object> map = new HashMap<>();
        map.put("financeId", finance.getFinanceId());
        map.put("activityId", finance.getActivityId());
        map.put("clubId", finance.getClubId());
        map.put("category", finance.getCategory());
        map.put("amount", finance.getAmount());
        map.put("invoiceFile", finance.getInvoiceFile());
        map.put("description", finance.getDescription());
        map.put("type", finance.getType());
        map.put("status", finance.getStatus());
        map.put("approverId", finance.getApproverId());
        map.put("rejectReason", finance.getRejectReason());
        map.put("createTime", finance.getCreateTime());
        return map;
    }
}
