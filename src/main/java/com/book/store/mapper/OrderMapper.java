package com.book.store.mapper;

import com.book.store.entity.Order;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface OrderMapper {

    /**
     * 插入一条记录
     * @param order 订单表
     * @return 结果
     */
    int insert(Order order);

    /**
     * 修改一条记录
     * @param order 订单表
     * @return 结果
     */
    int update(Order order);

    /**
     * 删除一条记录
     * @param ids 用户
     * @return 结果
     */
    int delete(Collection<Long> ids);

    /**
     * 查询分页
     * @param order 查询参数
     * @return 结果
     */
    List<Order> list(Order order);

    /**
     * 查询一条记录
     * @param id 订单表id
     * @return 结果
     */
     Order selectOne(Long id);
}
