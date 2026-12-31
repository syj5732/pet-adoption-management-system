package com.pet.adopt.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.Menu;

import java.util.List;

public interface MenuService extends IService<Menu> {
    /**
     * 获取当前登录用户的动态菜单树
     */
    R<List<Menu>> getUserMenus();
}
