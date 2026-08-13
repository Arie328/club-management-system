package com.mana.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mana.club.entity.OperationLog;

public interface OperationLogService extends IService<OperationLog> {
    Page<OperationLog> getLogList(int page, int size, String action);
    void addLog(String userId, String userName, String action, String details);
    void clearLogs();
}
