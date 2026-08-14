package com.xs.ai.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.xs.ai.Entity.Order;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
