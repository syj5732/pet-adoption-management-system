package com.pet.adopt.controller;

import com.pet.adopt.common.R;
import com.pet.adopt.entity.Menu;
import com.pet.adopt.service.MenuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /**
     * 获取当前登录用户的动态菜单树
     */
    @GetMapping("/user")
    public R<List<Menu>> getUserMenus() {
        return menuService.getUserMenus();
    }
}
