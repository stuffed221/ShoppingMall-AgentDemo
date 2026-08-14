package com.xs.ai.Service.imp;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.xs.ai.Entity.Store;
import com.xs.ai.Mapper.StoreMapper;
import com.xs.ai.Service.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class StoreServiceI implements StoreService {

    @Autowired
    private StoreMapper storeMapper;

    @Override
    public List<Store> findAll() {
        QueryWrapper<Store> qw = new QueryWrapper<>();
        // 库存多的放前面
        qw.orderByDesc("store_stock");
        return storeMapper.selectList(qw);
    }

    @Override
    public List<Store> findByName(String name) {
        QueryWrapper<Store> qw = new QueryWrapper<>();
        // 仿 demo2 写法:条件为空则不加 where
        qw.like(!StringUtils.isEmpty(name), "store_name", name)
                .eq("store_status", 1)
                .orderByDesc("store_stock");
        return storeMapper.selectList(qw);
    }

    @Override
    public List<Store> findByCategory(String category) {
        QueryWrapper<Store> qw = new QueryWrapper<>();
        qw.eq(!StringUtils.isEmpty(category), "store_category", category)
          .eq("store_status", 1)
          .orderByDesc("store_stock");
        return storeMapper.selectList(qw);
    }

    @Override
    public Store findById(Long id) {
        return storeMapper.selectById(id);
    }

    @Override
    public void add(Store store) {
        store.setStoreStatus(1);
        store.setStoreCreateTime(now());
        store.setStoreUpdateTime(now());
        storeMapper.insert(store);
    }

    @Override
    public void update(Store store) {
        store.setStoreUpdateTime(now());
        storeMapper.updateById(store);
    }

    @Override
    public void delete(Long id) {
        storeMapper.deleteById(id);
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
