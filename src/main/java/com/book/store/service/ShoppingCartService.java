package com.book.store.service;

import com.book.store.entity.ShoppingCart;
import com.github.pagehelper.Page;

import java.util.Collection;
import java.util.List;

public interface ShoppingCartService {

    /**
     * 新增购物车
     *
     * @param shoppingCart 购物车
     * @return 保存后购物车
     */
    ShoppingCart insert(ShoppingCart shoppingCart);

    /**
     * 修改购物车
     *
     * @param shoppingCart 购物车
     * @return 保存后的购物车
     */
    ShoppingCart update(ShoppingCart shoppingCart);

    /**
     * 删除购物车
     *
     * @param ids ids
     */
    void delete(Collection<Long> ids);

    /**
     * 分页查询购物车列表
     *
     * @param shoppingCart 查询参数
     * @return 分页列表
     */
    Page<ShoppingCart> page(ShoppingCart shoppingCart);

    /**
     * 查询购物车列表
     *
     * @param shoppingCart 查询参数
     * @return 列表
     */
    List<ShoppingCart> list(ShoppingCart shoppingCart);

    /**
     * 通过查询购物车
     *
     * @param id 购物车id
     * @return 购物车
     */
    ShoppingCart selectOne(Long id);


}
