package com.pet.adopt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.AdoptApply;
import com.pet.adopt.entity.AdoptApplyVO;
import com.pet.adopt.entity.Pet;
import com.pet.adopt.entity.User;
import com.pet.adopt.entity.VisitRecord;
import com.pet.adopt.exception.CustomException;
import com.pet.adopt.mapper.AdoptApplyMapper;
import com.pet.adopt.mapper.PetMapper;
import com.pet.adopt.mapper.UserMapper;
import com.pet.adopt.mapper.VisitRecordMapper;
import com.pet.adopt.service.AdoptApplyService;
import com.pet.adopt.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class AdoptApplyServiceImpl extends ServiceImpl<AdoptApplyMapper, AdoptApply> implements AdoptApplyService {

    @Autowired
    private UserService userService;

    @Autowired
    private PetMapper petMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private VisitRecordMapper visitRecordMapper;

    @Override
    public R<Void> submitApply(AdoptApply apply) {
        // 1. 获取当前登录用户名
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new CustomException("请先登录");
        }
        String username = authentication.getName();

        // 2. 根据用户名查询用户信息以获取 userId
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new CustomException("用户不存在");
        }

        // 3. 设置申请单的默认属性
        apply.setUserId(user.getUserId());
        apply.setApplyStatus(0); // 0: 待初审
        apply.setIsVisited(0);   // 0: 未回访
        apply.setIsDeleted(0);   // 0: 正常
        apply.setApplyTime(LocalDateTime.now());
        apply.setUpdateTime(LocalDateTime.now());

        // 4. 校验宠物当前状态并更新为“审批中”
        log.info("正在尝试为宠物 ID: {} 提交申请", apply.getPetId());
        Pet pet = petMapper.selectById(apply.getPetId());
        if (pet == null) {
            log.error("数据库中找不到该宠物 ID: {}", apply.getPetId());
            throw new CustomException("宠物不存在");
        }
        if (pet.getPetStatus() != 0) {
            throw new CustomException("该宠物当前不可申请（状态：" + pet.getPetStatus() + "）");
        }
        // 更新宠物状态为 1：有申请在审批中
        pet.setPetStatus(1);
        petMapper.updateById(pet);

        // 5. 保存申请单
        this.save(apply);

        return R.success();
    }

    @Override
    public R<Page<AdoptApply>> getMyList(Integer pageNum, Integer pageSize) {
        // 1. 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        if (user == null) throw new CustomException("用户不存在");

        // 2. 分页查询该用户的申请记录
        Page<AdoptApply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AdoptApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdoptApply::getUserId, user.getUserId())
               .eq(AdoptApply::getIsDeleted, 0)
               .orderByDesc(AdoptApply::getApplyTime);

        return R.success(this.page(page, wrapper));
    }

    @Override
    public R<Page<AdoptApplyVO>> getAdminPage(Integer pageNum, Integer pageSize, Integer applyStatus, String realName) {
        Page<AdoptApply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AdoptApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(applyStatus != null, AdoptApply::getApplyStatus, applyStatus)
               .like(realName != null && !realName.isEmpty(), AdoptApply::getRealName, realName)
               .eq(AdoptApply::getIsDeleted, 0)
               .orderByDesc(AdoptApply::getApplyTime);

        Page<AdoptApply> resultPage = this.page(page, wrapper);

        // 🌟 核心优化：将 Entity 转换为 VO，并填充宠物名称
        Page<AdoptApplyVO> voPage = new Page<>();
        voPage.setCurrent(resultPage.getCurrent());
        voPage.setSize(resultPage.getSize());
        voPage.setTotal(resultPage.getTotal());

        List<AdoptApplyVO> voList = resultPage.getRecords().stream().map(apply -> {
            AdoptApplyVO vo = new AdoptApplyVO();
            org.springframework.beans.BeanUtils.copyProperties(apply, vo);

            // 关联查询宠物名称
            Pet pet = petMapper.selectById(apply.getPetId());
            if (pet != null) {
                vo.setPetName(pet.getPetName());
            }

            // 🌟 核心修复：关联查询用户电话
            User user = userMapper.selectById(apply.getUserId());
            if (user != null) {
                vo.setPhone(user.getPhone());
            }

            return vo;
        }).collect(java.util.stream.Collectors.toList());

        voPage.setRecords(voList);
        return R.success(voPage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> auditApply(Long applyId, Integer status, String opinion) {
        AdoptApply apply = this.getById(applyId);
        if (apply == null || apply.getIsDeleted() == 1) {
            throw new CustomException("申请单不存在");
        }

        // 更新审核状态和意见
        apply.setApplyStatus(status);
        apply.setAuditOpinion(opinion);
        apply.setUpdateTime(LocalDateTime.now());

        // 获取当前管理员ID（可选）
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User admin = userService.getUserByUsername(username);
        if (admin != null) {
            apply.setAuditUserId(admin.getUserId());
        }

        this.updateById(apply);

        // 🌟 核心修复：根据审核结果更新宠物状态并自动创建回访记录
        if (status == 1) {
            // 1. 审核通过：宠物状态改为“2：已被成功领养”
            Pet pet = petMapper.selectById(apply.getPetId());
            if (pet != null) {
                pet.setPetStatus(2);
                petMapper.updateById(pet);
            }

            // 2. 自动创建回访记录（预计7天后回访）
            VisitRecord visitRecord = new VisitRecord();
            visitRecord.setApplyId(applyId);
            visitRecord.setStageTag("7天回访"); // 🌟 修复：设置回访阶段标签
            visitRecord.setVisitTime(LocalDateTime.now().plusDays(7)); // 7天后
            visitRecord.setVisitStatus(0); // 0: 待回访
            visitRecord.setVisitContent("系统自动生成的回访任务，待管理员执行。"); // 🌟 修复：设置默认回访内容
            visitRecord.setIsDeleted(0);
            visitRecord.setCreateTime(LocalDateTime.now());

            // 🌟 修复：设置操作人ID（当前审核的管理员）
            if (admin != null) {
                visitRecord.setOperatorUserId(admin.getUserId());
            }

            visitRecordMapper.insert(visitRecord);
            log.info("审核通过，已自动为申请单 {} 创建回访任务", applyId);

            // 🌟 核心修复：更新申请单的下次回访时间
            apply.setNextVisitTime(LocalDateTime.now().plusDays(7));
            this.updateById(apply);
            log.info("已更新申请单 {} 的下次回访时间为: {}", applyId, apply.getNextVisitTime());

        } else if (status == 2) {
            // 3. 审核驳回：宠物状态恢复为“0：待领养”
            Pet pet = petMapper.selectById(apply.getPetId());
            if (pet != null) {
                pet.setPetStatus(0);
                petMapper.updateById(pet);
            }
        }

        return R.success();
    }
}
