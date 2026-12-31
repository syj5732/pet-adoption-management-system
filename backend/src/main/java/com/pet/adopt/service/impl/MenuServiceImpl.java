package com.pet.adopt.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.Menu;
import com.pet.adopt.entity.User;
import com.pet.adopt.exception.CustomException;
import com.pet.adopt.mapper.MenuMapper;
import com.pet.adopt.service.MenuService;
import com.pet.adopt.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    @Autowired
    private UserService userService;

    @Autowired
    private MenuMapper menuMapper;

    @Override
    public R<List<Menu>> getUserMenus() {
        // 1. 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new CustomException("请先登录");
        }
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new CustomException("用户不存在");
        }

        // 2. 查询该用户拥有的所有菜单权限（平铺列表）
        List<Menu> allMenus = menuMapper.selectMenusByUserId(user.getUserId());

        // 3. 过滤掉按钮类型（F），只保留目录（M）和菜单（C）用于前端路由
        List<Menu> routeMenus = allMenus.stream()
                .filter(menu -> !"F".equals(menu.getMenuType()))
                .collect(Collectors.toList());

        // 4. 构建树形结构
        List<Menu> tree = buildMenuTree(routeMenus, 0L);

        return R.success(tree);
    }

    /**
     * 递归构建菜单树
     */
    private List<Menu> buildMenuTree(List<Menu> menus, Long parentId) {
        return menus.stream()
                .filter(menu -> menu.getParentId().equals(parentId))
                .peek(menu -> {
                    // 递归查找子节点并设置到 children 字段
                    menu.setChildren(buildMenuTree(menus, menu.getMenuId()));
                })
                .collect(Collectors.toList());
    }
}
