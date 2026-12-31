package com.pet.adopt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.Banner;
import com.pet.adopt.mapper.BannerMapper;
import com.pet.adopt.service.BannerService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.List;

@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements BannerService {

    @Override
    public IPage<Banner> pageList(int pageNum, int pageSize, String title, Integer status) {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        // 标题模糊查询
        if (StringUtils.hasText(title)) {
            wrapper.like(Banner::getTitle, title);
        }
        // 状态筛选
        if (status != null) {
            wrapper.eq(Banner::getStatus, status);
        }
        // 按排序号升序
        wrapper.orderByAsc(Banner::getSortOrder);
        // Page 是 IPage 的实现类，这里返回 IPage<Banner> 完全兼容
        return this.page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public List<Banner> getFrontBannerList() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        // 只查询 启用、未删除 的轮播图
        wrapper.eq(Banner::getStatus, 0)
                .eq(Banner::getIsDeleted, 0)
                .orderByAsc(Banner::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    public R<Void> addBanner(Banner banner) {
        // 非空校验
        if (!StringUtils.hasText(banner.getImageUrl())) {
            return R.error("轮播图片地址不能为空");
        }
        // 默认值
        if (banner.getStatus() == null) {
            banner.setStatus(0);
        }
        if (banner.getSortOrder() == null) {
            banner.setSortOrder(0);
        }
        banner.setIsDeleted(0);
        this.save(banner);
        return R.success(null);
    }

    @Override
    public R<Void> updateBanner(Banner banner) {
        if (banner.getBannerId() == null) {
            return R.error("轮播图ID不能为空");
        }
        this.updateById(banner);
        return R.success(null);
    }

    @Override
    public R<Void> deleteBanner(Long bannerId) {
        if (bannerId == null) {
            return R.error("轮播图ID不能为空");
        }
        this.removeById(bannerId);
        return R.success(null);
    }
}
