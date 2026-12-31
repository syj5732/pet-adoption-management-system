package com.pet.adopt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.News;
import com.pet.adopt.mapper.NewsMapper;
import com.pet.adopt.service.NewsService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class NewsServiceImpl extends ServiceImpl<NewsMapper, News> implements NewsService {

    @Override
    public IPage<News> pageList(int pageNum, int pageSize, String title, Integer category, Integer status) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        // 标题模糊查询
        if (StringUtils.hasText(title)) {
            wrapper.like(News::getTitle, title);
        }
        // 分类筛选
        if (category != null) {
            wrapper.eq(News::getCategory, category);
        }
        // 状态筛选
        if (status != null) {
            wrapper.eq(News::getStatus, status);
        }
        // 按创建时间倒序
        wrapper.orderByDesc(News::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public R<Void> addNews(News news) {
        // 非空校验
        if (!StringUtils.hasText(news.getTitle())) {
            return R.error("资讯标题不能为空");
        }
        if (!StringUtils.hasText(news.getContent())) {
            return R.error("资讯内容不能为空");
        }

        // 默认值初始化（publisherId已在Controller层设置）
        if (news.getCategory() == null) {
            news.setCategory(0);
        }
        if (news.getStatus() == null) {
            news.setStatus(0); // 默认草稿状态
        }
        if (news.getViewCount() == null) {
            news.setViewCount(0); // 初始浏览量为0
        }
        news.setIsDeleted(0);
        this.save(news);
        return R.success(null);
    }

    @Override
    public R<Void> updateNews(News news) {
        if (news.getNewsId() == null) {
            return R.error("资讯ID不能为空");
        }

        // 🌟 核心修复：先查询现有记录，保留未传递的字段
        News existNews = this.getById(news.getNewsId());
        if (existNews == null || existNews.getIsDeleted() == 1) {
            return R.error("资讯不存在或已被删除");
        }

        // 只更新允许修改的字段
        if (news.getTitle() != null) {
            existNews.setTitle(news.getTitle());
        }
        if (news.getContent() != null) {
            existNews.setContent(news.getContent());
        }
        if (news.getCategory() != null) {
            existNews.setCategory(news.getCategory());
        }
        if (news.getStatus() != null) {
            existNews.setStatus(news.getStatus());
        }
        if (news.getRemark() != null) {
            existNews.setRemark(news.getRemark());
        }

        // 更新数据库
        this.updateById(existNews);
        return R.success(null);
    }

    @Override
    public R<Void> deleteNews(Long newsId) {
        if (newsId == null) {
            return R.error("资讯ID不能为空");
        }
        this.removeById(newsId);
        return R.success(null);
    }
}
