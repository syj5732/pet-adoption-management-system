package com.pet.adopt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.Banner;
import java.util.List;

public interface BannerService extends IService<Banner> {

    /**
     * 后台分页查询轮播图
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param title 标题模糊查询
     * @param status 状态 0启用 1停用
     * @return 分页数据
     */
    IPage<Banner> pageList(int pageNum, int pageSize, String title, Integer status);

    /**
     * 前台查询启用状态的轮播图（按排序升序）
     * @return 轮播图列表
     */
    List<Banner> getFrontBannerList();

    /**
     * 新增轮播图
     */
    R<Void> addBanner(Banner banner);

    /**
     * 编辑轮播图
     */
    R<Void> updateBanner(Banner banner);

    /**
     * 逻辑删除轮播图
     */
    R<Void> deleteBanner(Long bannerId);
}
