package com.mana.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mana.club.entity.OperationLog;
import com.mana.club.mapper.OperationLogMapper;
import com.mana.club.service.OperationLogService;
import org.springframework.stereotype.Service;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {
    
    @Override
    public Page<OperationLog> getLogList(int page, int size, String action) {
        Page<OperationLog> pageParam = new Page<>(page, size);
        pageParam.setSearchCount(true);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (action != null && !action.isEmpty()) {
            wrapper.eq(OperationLog::getAction, action);
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);
        Page<OperationLog> result = this.page(pageParam, wrapper);
        result.setCurrent(page);
        result.setSize(size);
        result.setPages(result.getTotal() > 0 ? (int) Math.ceil((double) result.getTotal() / size) : 0);
        return result;
    }
    
    @Override
    public void addLog(String userId, String userName, String action, String details) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUserName(userName);
        log.setAction(action);
        log.setDetails(details);
        this.save(log);
    }
    
    @Override
    public void clearLogs() {
        this.remove(new LambdaQueryWrapper<>());
    }
}
