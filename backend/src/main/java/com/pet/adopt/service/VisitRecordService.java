package com.pet.adopt.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pet.adopt.entity.VisitRecord;

public interface VisitRecordService extends IService<VisitRecord> {
    // 继承 IService 自带所有基础 CRUD，不需要额外写方法
}
