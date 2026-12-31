package com.pet.adopt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.AdoptApply;
import com.pet.adopt.entity.AdoptApplyVO;
import com.pet.adopt.service.AdoptApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/adopt")
public class AdoptApplyController {
    @Autowired
    private AdoptApplyService adoptApplyService;

    /**
     * 提交领养申请（前台用户）
     */
    @PostMapping("/apply")
    @PreAuthorize("hasRole('USER')")
    public R<Void> applyAdopt(@RequestBody AdoptApply apply) {
        return adoptApplyService.submitApply(apply);
    }


    /**
     * 个人领养记录查询（前台用户）
     * @param pageNum
     * @param pageSize
     * @return
     */
    @GetMapping("/myList")
    @PreAuthorize("hasRole('USER')")
    public R<Page<AdoptApply>> getMyList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return adoptApplyService.getMyList(pageNum, pageSize);
    }


    /**
     * 管理员全量领养申请查询（仅限管理员）
     * @param pageNum
     * @param pageSize
     * @param applyStatus
     * @param realName 申请人姓名（模糊搜索）
     * @return
     */
    @GetMapping("/admin/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Page<AdoptApplyVO>> getAdminPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer applyStatus,
            @RequestParam(required = false) String realName) {
        return adoptApplyService.getAdminPage(pageNum, pageSize, applyStatus, realName);
    }

    /**
     * 领养申请审核（仅限管理员）
     * @param applyId 申请单ID
     * @param status 审核状态：1-通过，2-驳回
     * @param opinion 审核意见
     */
    @PutMapping("/audit")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> auditApply(
            @RequestParam Long applyId,
            @RequestParam Integer status,
            @RequestParam(required = false) String opinion) {
        log.info("管理员正在审核申请单: applyId={}, status={}, opinion={}", applyId, status, opinion);
        return adoptApplyService.auditApply(applyId, status, opinion);
    }
}
