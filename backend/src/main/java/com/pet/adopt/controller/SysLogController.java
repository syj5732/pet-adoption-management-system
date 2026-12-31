package com.pet.adopt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.SysLog;
import com.pet.adopt.service.SysLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/admin/log")
public class SysLogController {

    @Autowired
    private SysLogService sysLogService;

    /**
     * 系统日志分页查询（仅限管理员）
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Page<SysLog>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String operatorName,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {

        Page<SysLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();

        // 🌟 增加模糊搜索和精确筛选
        wrapper.like(operatorName != null, SysLog::getOperatorName, operatorName)
               .like(title != null, SysLog::getTitle, title)
               .eq(status != null, SysLog::getStatus, status)
               .orderByDesc(SysLog::getLogTime);

        Page<SysLog> result = sysLogService.page(page, wrapper);
        return R.success(result);
    }

    /**
     * 删除日志（仅限管理员）
     */
    @DeleteMapping("/delete/{logId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> delete(@PathVariable Long logId) {
        boolean remove = sysLogService.removeById(logId);
        if (!remove) {
            log.warn("尝试删除不存在的日志ID: {}", logId);
        }
        return R.success();
    }
}
