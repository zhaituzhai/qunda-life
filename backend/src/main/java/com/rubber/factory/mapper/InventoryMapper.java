package com.rubber.factory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rubber.factory.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    @Select("SELECT i.*, p.name AS product_name, p.spec AS product_spec, p.unit AS product_unit, p.type AS product_type " +
            "FROM inventory i LEFT JOIN product p ON i.product_id = p.id " +
            "WHERE i.deleted = 0 AND p.deleted = 0 ORDER BY p.type, p.name")
    List<Inventory> selectWithProduct();
}
