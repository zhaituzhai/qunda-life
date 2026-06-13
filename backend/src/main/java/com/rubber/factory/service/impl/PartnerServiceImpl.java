package com.rubber.factory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rubber.factory.entity.Partner;
import com.rubber.factory.mapper.PartnerMapper;
import com.rubber.factory.service.PartnerService;
import org.springframework.stereotype.Service;

@Service
public class PartnerServiceImpl extends ServiceImpl<PartnerMapper, Partner> implements PartnerService {
}
