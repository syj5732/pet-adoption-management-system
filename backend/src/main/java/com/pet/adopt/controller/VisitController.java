package com.pet.adopt.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.AdoptApply;
import com.pet.adopt.entity.Pet;
import com.pet.adopt.entity.User;
import com.pet.adopt.entity.VisitRecord;
import com.pet.adopt.entity.VisitRecordVO;
import com.pet.adopt.mapper.AdoptApplyMapper;
import com.pet.adopt.mapper.PetMapper;
import com.pet.adopt.mapper.UserMapper;
import com.pet.adopt.mapper.VisitRecordMapper;
import com.pet.adopt.service.UserService;
import com.pet.adopt.service.VisitRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/visit")
public class VisitController {

    @Autowired
    private VisitRecordService visitRecordService;

    @Autowired
    private VisitRecordMapper visitRecordMapper;

    @Autowired
    private AdoptApplyMapper adoptApplyMapper;

    @Autowired
    private PetMapper petMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    /**
     * 待回访任务查询（仅限管理员）
     */
    @GetMapping("/admin/todo")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Page<VisitRecordVO>> todoVisit(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String petName,
            @RequestParam(required = false) String stageTag) {

        // 如果需要根据领养人姓名或宠物名称搜索，需要先找到对应的applyId列表
        java.util.Set<Long> targetApplyIds = null;

        if ((realName != null && !realName.isEmpty()) || (petName != null && !petName.isEmpty())) {
            targetApplyIds = new java.util.HashSet<>();

            // 1. 根据条件查询申请单
            LambdaQueryWrapper<AdoptApply> applyWrapper = new LambdaQueryWrapper<>();
            applyWrapper.eq(AdoptApply::getIsDeleted, 0);

            if (realName != null && !realName.isEmpty()) {
                applyWrapper.like(AdoptApply::getRealName, realName);
            }

            List<AdoptApply> applies = adoptApplyMapper.selectList(applyWrapper);

            // 2. 如果有宠物名称过滤，进一步筛选
            if (petName != null && !petName.isEmpty()) {
                for (AdoptApply apply : applies) {
                    Pet pet = petMapper.selectById(apply.getPetId());
                    if (pet != null && pet.getPetName() != null && pet.getPetName().contains(petName)) {
                        targetApplyIds.add(apply.getApplyId());
                    }
                }
            } else {
                // 只按姓名搜索
                for (AdoptApply apply : applies) {
                    targetApplyIds.add(apply.getApplyId());
                }
            }

            // 如果没有找到匹配的申请单，直接返回空结果
            if (targetApplyIds.isEmpty()) {
                Page<VisitRecordVO> emptyPage = new Page<>(pageNum, pageSize, 0);
                emptyPage.setRecords(new java.util.ArrayList<>());
                return R.success(emptyPage);
            }
        }

        Page<VisitRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VisitRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VisitRecord::getIsDeleted, 0)
                .eq(VisitRecord::getVisitStatus, 0)
                .in(targetApplyIds != null && !targetApplyIds.isEmpty(), VisitRecord::getApplyId, targetApplyIds)
                .eq(stageTag != null && !stageTag.isEmpty(), VisitRecord::getStageTag, stageTag)
                .orderByAsc(VisitRecord::getVisitTime);

        Page<VisitRecord> resultPage = visitRecordService.page(page, wrapper);

        // 🌟 核心修复：将 Entity 转换为 VO，并填充关联的宠物和用户信息
        Page<VisitRecordVO> voPage = new Page<>();
        voPage.setCurrent(resultPage.getCurrent());
        voPage.setSize(resultPage.getSize());
        voPage.setTotal(resultPage.getTotal());

        List<VisitRecordVO> voList = resultPage.getRecords().stream().map(record -> {
            VisitRecordVO vo = new VisitRecordVO();
            org.springframework.beans.BeanUtils.copyProperties(record, vo);

            // 1. 通过 applyId 找到申请单
            AdoptApply apply = adoptApplyMapper.selectById(record.getApplyId());
            if (apply != null) {
                // 2. 通过申请单找到宠物名称
                Pet pet = petMapper.selectById(apply.getPetId());
                if (pet != null) vo.setPetName(pet.getPetName());

                // 3. 🌟 核心修复：姓名取自申请表，电话取自用户表（因为申请表目前无电话字段）
                vo.setRealName(apply.getRealName());

                User user = userMapper.selectById(apply.getUserId());
                if (user != null) {
                    vo.setPhone(user.getPhone());
                }
            }
            return vo;
        }).collect(java.util.stream.Collectors.toList());

        voPage.setRecords(voList);
        return R.success(voPage);
    }

    /**
     * 提交回访记录（仅限管理员）
     */
    @PostMapping("/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> submitVisit(@RequestBody VisitRecord record) {
        log.info("========================================");
        log.info("📥 收到回访提交请求");
        log.info("📥 接收到的 visitId: {}", record.getVisitId());
        log.info("📥 接收到的 applyId: {}", record.getApplyId());
        log.info("📥 接收到的 stageTag: {}", record.getStageTag());
        log.info("========================================");

        // 🌟 核心修复：从 Spring Security 上下文获取当前管理员 ID
        User admin = null;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            admin = userService.getUserByUsername(username);
            if (admin != null) {
                record.setOperatorUserId(admin.getUserId());
            }
        }

        if (record.getVisitId() != null) {
            // === UPDATE 现有回访记录 ===
            log.info("🌟 检测到 visitId={}, 执行 UPDATE 操作", record.getVisitId());

            // 1. 查询现有记录
            VisitRecord existingRecord = visitRecordService.getById(record.getVisitId());
            if (existingRecord == null) {
                log.error("❌ 回访记录不存在: visitId={}", record.getVisitId());
                return R.error("回访记录不存在");
            }

            log.info("✅ 找到现有记录: visitId={}, stageTag={}", existingRecord.getVisitId(), existingRecord.getStageTag());

            // 2. 更新字段
            existingRecord.setVisitTime(record.getVisitTime());
            existingRecord.setVisitContent(record.getVisitContent());

            // 🌟 核心修复：回访完成后，将 visitStatus 设为 2（已回访），不再显示在待回访列表中
            // record.getVisitStatus() 的 0/1 仅用于标记宠物健康状况，存入 remark 或单独字段
            existingRecord.setVisitStatus(2); // 2 = 已回访完成

            // 如果用户选择了“异常”，在备注中标记
            boolean isAbnormal = (record.getVisitStatus() != null && record.getVisitStatus() == 1);

            if (isAbnormal) {
                String abuseRemark = "【异常警告】" + (record.getRemark() != null ? record.getRemark() : "");
                existingRecord.setRemark(abuseRemark);
                log.warn("⚠️ 检测到异常回访记录，已标记: visitId={}", existingRecord.getVisitId());

                // 🌟 核心修复：触发紧急干预措施
                triggerEmergencyIntervention(existingRecord, admin);
            } else {
                existingRecord.setRemark(record.getRemark());
            }

            existingRecord.setVisitImages(record.getVisitImages());
            if (admin != null) {
                existingRecord.setOperatorUserId(admin.getUserId());
            }
            existingRecord.setUpdateTime(LocalDateTime.now());

            visitRecordService.updateById(existingRecord);
            log.info("回访记录更新成功");

            // 3. 🌟 核心：根据当前阶段计算下次回访时间（仅在正常情况下执行）
            if (!isAbnormal) {
            String currentStage = existingRecord.getStageTag();
            LocalDateTime nextTime = null;
            String nextStage = null;

            if ("7天回访".equals(currentStage)) {
                nextStage = "百日回访";
                nextTime = LocalDateTime.now().plusDays(100);
            } else if ("百日回访".equals(currentStage)) {
                nextStage = "年度回访";
                nextTime = LocalDateTime.now().plusDays(365);
            } else if ("年度回访".equals(currentStage)) {
                // 回访流程结束，不再创建新任务
                nextStage = null;
                nextTime = null;
                log.info("年度回访已完成，该宠物的回访流程全部结束");
            }

            // 4. 更新申请单的 nextVisitTime
            AdoptApply apply = adoptApplyMapper.selectById(existingRecord.getApplyId());
            if (apply != null) {
                apply.setNextVisitTime(nextTime);
                apply.setUpdateTime(LocalDateTime.now());
                adoptApplyMapper.updateById(apply);
                log.info("已更新申请单 {} 的下次回访时间为: {}", apply.getApplyId(), nextTime);
            }

            // 5. 如果还有下一次回访，创建新的待回访记录
            if (nextStage != null && nextTime != null) {
                VisitRecord newVisitRecord = new VisitRecord();
                newVisitRecord.setApplyId(existingRecord.getApplyId());
                newVisitRecord.setStageTag(nextStage);
                newVisitRecord.setVisitTime(nextTime);
                newVisitRecord.setVisitStatus(0); // 待回访
                newVisitRecord.setVisitContent("系统自动生成的" + nextStage + "任务，待管理员执行。");
                newVisitRecord.setIsDeleted(0);
                newVisitRecord.setCreateTime(LocalDateTime.now());
                if (admin != null) {
                    newVisitRecord.setOperatorUserId(admin.getUserId());
                }

                visitRecordMapper.insert(newVisitRecord);
                log.info("回访完成，已自动创建下一个阶段 [{}] 的回访任务", nextStage);
            }
            } else {
                log.info("⚠️ 检测到异常情况，跳过正常回访阶段推进，仅执行紧急干预措施");
            }

        } else {
            // === INSERT 新回访记录（理论上不应该走到这里）===
            log.warn("⚠️ 接收到没有 visitId 的回访提交请求，执行 INSERT 操作");
            log.warn("⚠️ 接收到的 record 对象: {}", record);
            record.setIsDeleted(0);
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());
            visitRecordService.save(record);
        }

        return R.success();
    }

    /**
     * 🌟 核心方法：触发紧急干预措施（冻结用户、回收宠物、创建紧急任务）
     */
    private void triggerEmergencyIntervention(VisitRecord visitRecord, User admin) {
        log.warn("🚨 开始执行紧急干预措施...");

        try {
            // 1. 查询申请单信息
            AdoptApply apply = adoptApplyMapper.selectById(visitRecord.getApplyId());
            if (apply == null) {
                log.error("❌ 申请单不存在: applyId={}", visitRecord.getApplyId());
                return;
            }

            Long userId = apply.getUserId();
            Long petId = apply.getPetId();

            // 2. 冻结领养人账号
            User user = userMapper.selectById(userId);
            if (user != null) {
                user.setStatus(1); // 1-禁用
                user.setRemark("【账号冻结】" + LocalDateTime.now() + " 因回访发现虐待/异常情况，系统自动冻结。详情见回访记录ID: " + visitRecord.getVisitId());
                user.setUpdateTime(LocalDateTime.now());
                userMapper.updateById(user);
                log.warn("⚠️ 已冻结用户账号: userId={}, username={}", userId, user.getUsername());
            }

            // 3. 更改宠物状态为“紧急回收中”
            Pet pet = petMapper.selectById(petId);
            if (pet != null) {
                pet.setPetStatus(4); // 4-紧急回收中
                pet.setUpdateTime(LocalDateTime.now());
                petMapper.updateById(pet);
                log.warn("⚠️ 已将宠物状态改为紧急回收中: petId={}, petName={}", petId, pet.getPetName());
            }

            // 4. 创建紧急干预任务记录
            VisitRecord emergencyTask = new VisitRecord();
            emergencyTask.setApplyId(visitRecord.getApplyId());
            emergencyTask.setStageTag("紧急干预");
            emergencyTask.setVisitTime(LocalDateTime.now().plusHours(24)); // 24小时内必须处理
            emergencyTask.setVisitContent("【紧急任务】发现虐待/异常情况，需立即上门回收宠物并调查。原始回访记录ID: " + visitRecord.getVisitId());
            emergencyTask.setVisitStatus(0); // 待处理
            emergencyTask.setTaskType(1); // 1-紧急干预任务
            emergencyTask.setIsDeleted(0);
            emergencyTask.setCreateTime(LocalDateTime.now());
            emergencyTask.setUpdateTime(LocalDateTime.now());
            if (admin != null) {
                emergencyTask.setOperatorUserId(admin.getUserId()); // 分配给当前管理员
            }

            visitRecordMapper.insert(emergencyTask);
            log.warn("🚨 已创建紧急干预任务: taskId={}", emergencyTask.getVisitId());

        } catch (Exception e) {
            log.error("❌ 紧急干预措施执行失败", e);
            // 不抛出异常，避免影响主流程
        }
    }

    /**
     * 🌟 新增：解决紧急干预任务（将宠物状态改回待领养）
     */
    @PostMapping("/admin/resolve-emergency/{visitId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> resolveEmergencyTask(@PathVariable Long visitId) {
        log.info("🌟 开始解决紧急干预任务: visitId={}", visitId);

        try {
            // 1. 查询回访记录
            VisitRecord visitRecord = visitRecordMapper.selectById(visitId);
            if (visitRecord == null) {
                return R.error("回访记录不存在");
            }

            // 2. 确认是紧急干预任务
            if (visitRecord.getTaskType() == null || visitRecord.getTaskType() != 1) {
                return R.error("该任务不是紧急干预任务");
            }

            // 3. 查询申请单和宠物
            AdoptApply apply = adoptApplyMapper.selectById(visitRecord.getApplyId());
            if (apply == null) {
                return R.error("申请单不存在");
            }

            Pet pet = petMapper.selectById(apply.getPetId());
            if (pet == null) {
                return R.error("宠物不存在");
            }

            // 4. 将宠物状态改为“待领养”
            pet.setPetStatus(0); // 0-待领养
            pet.setUpdateTime(LocalDateTime.now());
            petMapper.updateById(pet);
            log.info("✅ 已将宠物状态改为待领养: petId={}, petName={}", pet.getPetId(), pet.getPetName());

            // 5. 更新回访记录状态为已完成
            visitRecord.setVisitStatus(2); // 2-已完成
            visitRecord.setRemark("【已解决】" + (visitRecord.getRemark() != null ? visitRecord.getRemark() : ""));
            visitRecord.setUpdateTime(LocalDateTime.now());
            visitRecordMapper.updateById(visitRecord);
            log.info("✅ 紧急干预任务已标记为完成: visitId={}", visitId);

            return R.success();

        } catch (Exception e) {
            log.error("❌ 解决紧急干预任务失败", e);
            return R.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 回访记录列表查询（仅限管理员）
     */
    @GetMapping("/admin/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Page<VisitRecord>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<VisitRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VisitRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VisitRecord::getIsDeleted, 0);
        Page<VisitRecord> result = visitRecordService.page(page, wrapper);
        return R.success(result);
    }

    /**
     * 编辑回访记录（仅限管理员）
     */
    @PutMapping("/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> update(@RequestBody VisitRecord record) {
        record.setUpdateTime(LocalDateTime.now());
        visitRecordService.updateById(record);
        return R.success();
    }

    /**
     * 删除回访记录（仅限管理员）
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> delete(@PathVariable Long id) {
        VisitRecord record = new VisitRecord();
        record.setVisitId(id);
        record.setIsDeleted(1);
        record.setUpdateTime(LocalDateTime.now());
        visitRecordService.updateById(record);
        return R.success();
    }
}
