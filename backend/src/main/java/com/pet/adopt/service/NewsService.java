package com.pet.adopt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.News;

public interface NewsService extends IService<News> {

    /**
     * 后台分页查询资讯公告
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param title 标题模糊查询
     * @param category 资讯分类
     * @param status 发布状态
     * @return 分页数据
     */
    IPage<News> pageList(int pageNum, int pageSize, String title, Integer category, Integer status);

    /**
     * 新增资讯/公告
     */
    R<Void> addNews(News news);

    /**
     * 编辑资讯/公告
     */
    R<Void> updateNews(News news);

    /**
     * 逻辑删除资讯/公告
     */
    R<Void> deleteNews(Long newsId);
}
