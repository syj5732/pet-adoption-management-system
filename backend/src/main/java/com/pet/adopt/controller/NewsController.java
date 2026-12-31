package com.pet.adopt.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.News;
import com.pet.adopt.entity.User;
import com.pet.adopt.service.NewsService;
import com.pet.adopt.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/news")
public class NewsController {

    @Autowired
    private NewsService newsService;

    @Autowired
    private UserService userService;

    /**
     * 分页查询资讯公告列表（仅限管理员）
     */
    @GetMapping("/admin/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<IPage<News>> pageList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer category,
            @RequestParam(required = false) Integer status) {
        IPage<News> page = newsService.pageList(pageNum, pageSize, title, category, status);
        return R.success(page);
    }

    /**
     * 【前台接口】分页查询已发布的资讯公告（公开访问，无需登录）
     */
    @GetMapping("/page")
    public R<IPage<News>> publicPageList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer category) {
        // 🌟 前台只查询已发布（status=1）且未删除的资讯
        IPage<News> page = newsService.pageList(pageNum, pageSize, null, category, 1);
        return R.success(page);
    }

    /**
     * 新增资讯/公告（仅限管理员）
     */
    @PostMapping("/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> add(@RequestBody News news) {
        log.info("🔍 新增资讯 - 接收到的数据: title={}, publisherId={}", news.getTitle(), news.getPublisherId());

        // 🌟 核心修复：获取当前登录用户ID作为发布者
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            User currentUser = userService.getUserByUsername(username);
            if (currentUser != null) {
                news.setPublisherId(currentUser.getUserId());
                log.info("✅ 新增资讯 - 设置发布者ID: {}, 用户名: {}", currentUser.getUserId(), username);
            } else {
                log.warn("⚠️ 新增资讯 - 未找到用户: {}", username);
            }
        } else {
            log.warn("⚠️ 新增资讯 - 用户未认证");
        }

        log.info("🔍 新增资讯 - 最终publisherId: {}", news.getPublisherId());
        return newsService.addNews(news);
    }

    /**
     * 编辑资讯/公告（仅限管理员）
     */
    @PutMapping("/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> update(@RequestBody News news) {
        log.info("🔍 编辑资讯 - 接收到的数据: newsId={}, title={}, category={}, status={}",
                news.getNewsId(), news.getTitle(), news.getCategory(), news.getStatus());
        return newsService.updateNews(news);
    }

    /**
     * 逻辑删除资讯/公告（仅限管理员）
     */
    @DeleteMapping("/admin/{newsId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> delete(@PathVariable Long newsId) {
        return newsService.deleteNews(newsId);
    }

    /**
     * 【前台接口】根据ID查询资讯详情（公开访问）
     */
    @GetMapping("/{newsId}")
    public R<News> getDetail(@PathVariable Long newsId) {
        News news = newsService.getById(newsId);
        if (news == null || news.getIsDeleted() == 1) {
            return R.error("资讯不存在或已下架");
        }
        return R.success(news);
    }

    /**
     * 【后台接口】根据ID查询资讯详情（仅限管理员）
     */
    @GetMapping("/admin/{newsId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<News> getAdminDetail(@PathVariable Long newsId) {
        News news = newsService.getById(newsId);
        return R.success(news);
    }
}
