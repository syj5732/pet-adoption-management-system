package com.pet.adopt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.AdoptApply;
import com.pet.adopt.entity.Pet;
import com.pet.adopt.mapper.AdoptApplyMapper;
import com.pet.adopt.mapper.PetMapper;
import com.pet.adopt.service.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PetServiceImpl extends ServiceImpl<PetMapper, Pet> implements PetService {

    @Autowired
    private AdoptApplyMapper adoptApplyMapper;

    @Override
    public R<Page<Pet>> getPetPage(Integer pageNum, Integer pageSize, String petType, String petBreed, String petStatus) {
        Page<Pet> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Pet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Pet::getIsDeleted, 0);

        if (StringUtils.hasText(petType)) {
            wrapper.like(Pet::getPetType, petType);
        }
        if (StringUtils.hasText(petBreed)) {
            wrapper.like(Pet::getPetBreed, petBreed);
        }
        if (StringUtils.hasText(petStatus)) {
            wrapper.eq(Pet::getPetStatus, petStatus);
        }
        wrapper.orderByDesc(Pet::getCreateTime);

        Page<Pet> petPage = this.page(page, wrapper);
        return R.success(petPage);
    }

    @Override
    public R<Void> addPet(Pet pet) {
        if (!StringUtils.hasText(pet.getPetName())) {
            return R.error("宠物名称不能为空");
        }
        if (!StringUtils.hasText(pet.getPetType())) {
            return R.error("宠物类型不能为空");
        }
        boolean save = this.save(pet);
        return save ? R.success(null) : R.error("新增宠物失败");
    }

    @Override
    public R<Void> updatePet(Pet pet) {
        if (pet.getPetId() == null) {
            return R.error("宠物ID不能为空");
        }
        Pet oldPet = this.getById(pet.getPetId());
        if (oldPet == null || oldPet.getIsDeleted() == 1) {
            return R.error("宠物信息不存在");
        }
        boolean update = this.updateById(pet);
        return update ? R.success(null) : R.error("编辑宠物失败");
    }

    @Override
    public R<Void> deletePet(Long petId) {
        if (petId == null) {
            return R.error("宠物ID不能为空");
        }
        Pet pet = this.getById(petId);
        if (pet == null || pet.getIsDeleted() == 1) {
            return R.error("宠物信息不存在");
        }

        // 🌟 核心修复：检查宠物状态，禁止删除“紧急回收中”和“已领养”的宠物
        if (pet.getPetStatus() != null && (pet.getPetStatus() == 2 || pet.getPetStatus() == 4)) {
            String statusText = pet.getPetStatus() == 2 ? "已领养" : "紧急回收中";
            return R.error("该宠物当前状态为【" + statusText + "】，不允许删除！");
        }

        // 🌟 检查并清理关联的领养申请与回访记录
        LambdaQueryWrapper<AdoptApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdoptApply::getPetId, petId)
               .eq(AdoptApply::getIsDeleted, 0);
        List<AdoptApply> applies = adoptApplyMapper.selectList(wrapper);

        if (!applies.isEmpty()) {
            // 1. 逻辑删除所有关联的申请单
            for (AdoptApply apply : applies) {
                apply.setIsDeleted(1);
                apply.setUpdateTime(LocalDateTime.now());
                adoptApplyMapper.updateById(apply);
            }
        }

        // 🌟 核心修复：使用逻辑删除而非物理删除，避免外键约束问题
        pet.setIsDeleted(1);
        pet.setUpdateTime(LocalDateTime.now());
        boolean update = this.updateById(pet);
        return update ? R.success(null) : R.error("删除宠物失败");
    }
}
