package com.book.store.service;

import com.book.store.entity.Store;
import com.github.pagehelper.Page;

import java.util.Collection;
import java.util.List;

public interface StoreService {

    /**
     * 新增书店表
     *
     * @param store 书店表
     * @return 保存后书店表
     */
    Store insert(Store store);

    /**
     * 修改书店表
     *
     * @param store 书店表
     * @return 保存后的书店表
     */
    Store update(Store store);

    /**
     * 删除书店表
     *
     * @param ids ids
     */
    void delete(Collection<Long> ids);

    /**
     * 分页查询书店表列表
     *
     * @param store 查询参数
     * @return 分页列表
     */
    Page<Store> page(Store store);

    /**
     * 查询书店表列表
     *
     * @param store 查询参数
     * @return 列表
     */
    List<Store> list(Store store);

    /**
     * 通过查询书店表
     *
     * @param id 书店表id
     * @return 书店表
     */
    Store selectOne(Long id);
}
