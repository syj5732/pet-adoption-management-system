package com.pet.adopt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.adopt.annotation.Log;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.Pet;
import com.pet.adopt.service.PetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/pet")
public class PetController {

    @Autowired
    private PetService petService;

    /**
     * 宠物分页查询（公开访问）
     * GET /pet/page
     */
    @GetMapping("/page")
    public R<Page<Pet>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String petType,
            @RequestParam(required = false) String petBreed,
            @RequestParam(required = false) String petStatus) {
        return petService.getPetPage(pageNum, pageSize, petType, petBreed, petStatus);
    }

    /**
     * 新增宠物档案（仅限管理员）
     * POST /pet/add
     */
    @PostMapping("/add")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Log(title = "宠物档案管理", businessType = 1)
    public R<Void> add(@RequestBody Pet pet) {
        return petService.addPet(pet);
    }

    /**
     * 编辑宠物信息（仅限管理员）
     * PUT /pet
     */
    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Log(title = "宠物档案管理", businessType = 2)
    public R<Void> update(@RequestBody Pet pet) {
        return petService.updatePet(pet);
    }

    /**
     * 删除宠物（仅限管理员）
     * DELETE /pet/delete/{petId}
     */
    @DeleteMapping("/delete/{petId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Log(title = "宠物档案管理", businessType = 3)
    public R<Void> delete(@PathVariable Long petId) {
        return petService.deletePet(petId);
    }
}
