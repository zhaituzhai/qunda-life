package com.rubber.factory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rubber.factory.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
