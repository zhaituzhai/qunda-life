package com.rubber.factory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rubber.factory.dto.SaleOrderDTO;
import com.rubber.factory.entity.SaleOrder;

import java.util.List;

public interface SaleOrderService extends IService<SaleOrder> {

    void saveOrder(SaleOrderDTO dto);

    List<SaleOrder> listWithDetail();
}
