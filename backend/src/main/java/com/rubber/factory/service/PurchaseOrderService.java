package com.rubber.factory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rubber.factory.dto.PurchaseOrderDTO;
import com.rubber.factory.entity.PurchaseOrder;

import java.util.List;

public interface PurchaseOrderService extends IService<PurchaseOrder> {

    void saveOrder(PurchaseOrderDTO dto);

    List<PurchaseOrder> listWithDetail();
}
