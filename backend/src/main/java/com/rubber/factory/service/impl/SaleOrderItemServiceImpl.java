package com.rubber.factory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rubber.factory.entity.SaleOrderItem;
import com.rubber.factory.mapper.SaleOrderItemMapper;
import com.rubber.factory.service.SaleOrderItemService;
import org.springframework.stereotype.Service;

@Service
public class SaleOrderItemServiceImpl extends ServiceImpl<SaleOrderItemMapper, SaleOrderItem> implements SaleOrderItemService {
}
