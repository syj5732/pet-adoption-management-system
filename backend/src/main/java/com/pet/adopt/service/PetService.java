package com.pet.adopt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.Pet;

public interface PetService extends IService<Pet> {

    /**
     * 宠物分页查询
     */
    R<Page<Pet>> getPetPage(Integer pageNum, Integer pageSize, String petType, String petBreed, String petStatus);

    /**
     * 新增宠物
     */
    R<Void> addPet(Pet pet);

    /**
     * 编辑宠物
     */
    R<Void> updatePet(Pet pet);

    /**
     * 删除宠物
     */
    R<Void> deletePet(Long petId);
}
