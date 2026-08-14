package com.xs.ai.Service;

import com.xs.ai.Entity.Store;

import java.util.List;

public interface StoreService {

    List<Store> findAll();

    List<Store> findByName(String name);

    List<Store> findByCategory(String category);

    Store findById(Long id);

    void add(Store store);

    void update(Store store);

    void delete(Long id);
}
