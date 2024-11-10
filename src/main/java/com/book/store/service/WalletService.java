package com.book.store.service;

import com.book.store.entity.Wallet;
import com.github.pagehelper.Page;

import java.util.Collection;
import java.util.List;

public interface WalletService {

    /**
     * 新增钱包
     *
     * @param wallet 钱包
     * @return 保存后钱包
     */
    Wallet insert(Wallet wallet);

    /**
     * 修改钱包
     *
     * @param wallet 钱包
     * @return 保存后的钱包
     */
    Wallet update(Wallet wallet);

    /**
     * 删除钱包
     *
     * @param ids ids
     */
    void delete(Collection<Long> ids);

    /**
     * 分页查询钱包列表
     *
     * @param wallet 查询参数
     * @return 分页列表
     */
    Page<Wallet> page(Wallet wallet);

    /**
     * 查询钱包列表
     *
     * @param wallet 查询参数
     * @return 列表
     */
    List<Wallet> list(Wallet wallet);

    /**
     * 通过查询钱包
     *
     * @param id 钱包id
     * @return 钱包
     */
    Wallet selectOne(Long id);
}
