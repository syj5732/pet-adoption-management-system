package com.pet.adopt.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pet.adopt.entity.VisitRecord;
import com.pet.adopt.mapper.VisitRecordMapper;
import com.pet.adopt.service.VisitRecordService;
import org.springframework.stereotype.Service;

@Service
public class VisitRecordServiceImpl extends ServiceImpl<VisitRecordMapper, VisitRecord>
        implements VisitRecordService {
    // 不需要额外代码，继承的方法已经够用
}
