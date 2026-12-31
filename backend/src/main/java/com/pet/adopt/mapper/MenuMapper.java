package com.pet.adopt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pet.adopt.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MenuMapper extends BaseMapper<Menu> {

    /**
     * 根据用户ID查询菜单权限树
     */
    @Select("SELECT m.* FROM sys_menu m " +
            "JOIN sys_role_menu rm ON m.menu_id = rm.menu_id " +
            "JOIN sys_user_role ur ON rm.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND m.is_deleted = 0 " +
            "ORDER BY m.order_num ASC")
    List<Menu> selectMenusByUserId(Long userId);
}
