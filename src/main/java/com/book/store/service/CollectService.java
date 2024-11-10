package com.book.store.service;

import com.book.store.entity.Collect;
import com.github.pagehelper.Page;

import java.util.Collection;
import java.util.List;

public interface CollectService {

    /**
     * 新增收藏表
     *
     * @param collect 收藏表
     * @return 保存后收藏表
     */
    Collect insert(Collect collect);

    /**
     * 修改收藏表
     *
     * @param collect 收藏表
     * @return 保存后的收藏表
     */
    Collect update(Collect collect);

    /**
     * 删除收藏表
     *
     * @param ids ids
     */
    void delete(Collection<Long> ids);

    /**
     * 分页查询收藏表列表
     *
     * @param collect 查询参数
     * @return 分页列表
     */
    Page<Collect> page(Collect collect);

    /**
     * 查询收藏表列表
     *
     * @param collect 查询参数
     * @return 列表
     */
    List<Collect> list(Collect collect);

    /**
     * 通过查询收藏表
     *
     * @param id 收藏表id
     * @return 收藏表
     */
    Collect selectOne(Long id);
}
