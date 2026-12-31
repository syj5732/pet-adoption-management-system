package com.pet.adopt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.AdoptApply;
import com.pet.adopt.entity.AdoptApplyVO;

public interface AdoptApplyService extends IService<AdoptApply> {
    /**
     * 提交领养申请
     */
    R<Void> submitApply(AdoptApply apply);

    /**
     * 查询个人领养记录
     */
    R<Page<AdoptApply>> getMyList(Integer pageNum, Integer pageSize);

    /**
     * 管理员分页查询领养申请
     */
    R<Page<AdoptApplyVO>> getAdminPage(Integer pageNum, Integer pageSize, Integer applyStatus, String realName);

    /**
     * 审核领养申请
     */
    R<Void> auditApply(Long applyId, Integer status, String opinion);
}
