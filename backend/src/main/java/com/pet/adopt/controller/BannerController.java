package com.pet.adopt.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.Banner;
import com.pet.adopt.service.BannerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    /**
     * 【前台接口】首页轮播图查询
     * 请求地址：GET /banner/list
     */
    @GetMapping("/list")
    public R<List<Banner>> getBannerList() {
        List<Banner> list = bannerService.getFrontBannerList();
        return R.success(list);
    }

    /**
     * 【后台接口】轮播图分页查询（仅限管理员）
     */
    @GetMapping("/admin/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<IPage<Banner>> pageList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        IPage<Banner> page = bannerService.pageList(pageNum, pageSize, title, status);
        return R.success(page);
    }

    /**
     * 【后台接口】新增轮播图（仅限管理员）
     */
    @PostMapping("/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> add(@RequestBody Banner banner) {
        return bannerService.addBanner(banner);
    }

    /**
     * 【后台接口】编辑轮播图（仅限管理员）
     */
    @PutMapping("/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> update(@RequestBody Banner banner) {
        return bannerService.updateBanner(banner);
    }

    /**
     * 【后台接口】删除轮播图（仅限管理员）
     */
    @DeleteMapping("/admin/{bannerId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Void> delete(@PathVariable Long bannerId) {
        return bannerService.deleteBanner(bannerId);
    }

    /**
     * 【后台接口】根据ID查询轮播图详情（仅限管理员）
     */
    @GetMapping("/admin/{bannerId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Banner> getInfo(@PathVariable Long bannerId) {
        Banner banner = bannerService.getById(bannerId);
        return R.success(banner);
    }
}
