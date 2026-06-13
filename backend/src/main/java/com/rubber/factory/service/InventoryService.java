package com.rubber.factory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rubber.factory.entity.Inventory;

import java.math.BigDecimal;
import java.util.List;

public interface InventoryService extends IService<Inventory> {

    List<Inventory> listWithProduct();

    void addStock(Long productId, BigDecimal quantity);

    void reduceStock(Long productId, BigDecimal quantity);
}
