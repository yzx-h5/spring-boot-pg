package com.book.store.service;

import com.book.store.entity.Order;
import com.github.pagehelper.Page;

import java.util.Collection;
import java.util.List;

public interface OrderService {

    /**
     * 新增订单表
     *
     * @param order 订单表
     * @return 保存后订单表
     */
    Order insert(Order order);

    /**
     * 修改订单表
     *
     * @param order 订单表
     * @return 保存后的订单表
     */
    Order update(Order order);

    /**
     * 删除订单表
     *
     * @param ids ids
     */
    void delete(Collection<Long> ids);

    /**
     * 分页查询订单表列表
     *
     * @param order 查询参数
     * @return 分页列表
     */
    Page<Order> page(Order order);

    /**
     * 查询订单表列表
     *
     * @param order 查询参数
     * @return 列表
     */
    List<Order> list(Order order);

    /**
     * 通过查询订单表
     *
     * @param id 订单表id
     * @return 订单表
     */
    Order selectOne(Long id);
}
