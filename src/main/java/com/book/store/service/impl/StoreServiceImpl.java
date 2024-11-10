package com.book.store.service.impl;

import com.book.store.entity.Store;
import com.book.store.mapper.StoreMapper;
import com.book.store.service.StoreService;
import com.book.store.util.PageUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

@Service
public class StoreServiceImpl implements StoreService {

    @Resource
    private StoreMapper storeMapper;

    @Override
    public Store insert(Store store) {
        storeMapper.insert(store);
        return store;
    }

    @Override
    public Store update(Store store) {
        storeMapper.update(store);
        return store;
    }

    @Override
    public void delete(Collection<Long> ids) {
        storeMapper.delete(ids);
    }

    @Override
    public Page<Store> page(Store store) {
        PageUtil.PageParam pageParam = PageUtil.getParam();
        PageHelper.startPage(pageParam.getPageNum(), pageParam.getPageSize());
        return (Page<Store>) storeMapper.list(store);
    }

    @Override
    public List<Store> list(Store store) {
        return storeMapper.list(store);
    }

    @Override
    public Store selectOne(Long id) {
        return storeMapper.selectOne(id);
    }
}
