package com.rubber.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rubber.factory.entity.Inventory;
import com.rubber.factory.mapper.InventoryMapper;
import com.rubber.factory.service.InventoryService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    @Override
    public List<Inventory> listWithProduct() {
        return baseMapper.selectWithProduct();
    }

    @Override
    public void addStock(Long productId, BigDecimal quantity) {
        Inventory inv = this.getOne(new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, productId));
        if (inv == null) {
            inv = new Inventory();
            inv.setProductId(productId);
            inv.setQuantity(quantity);
            this.save(inv);
        } else {
            inv.setQuantity(inv.getQuantity().add(quantity));
            this.updateById(inv);
        }
    }

    @Override
    public void reduceStock(Long productId, BigDecimal quantity) {
        Inventory inv = this.getOne(new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, productId));
        if (inv == null) {
            inv = new Inventory();
            inv.setProductId(productId);
            inv.setQuantity(quantity.negate());
            this.save(inv);
        } else {
            inv.setQuantity(inv.getQuantity().subtract(quantity));
            this.updateById(inv);
        }
    }
}
