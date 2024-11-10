package com.book.store.mapper;

import com.book.store.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ShoppingCartMapper {

    /**
     * 插入一条记录
     * @param shoppingCart 购物车
     * @return 结果
     */
    int insert(ShoppingCart shoppingCart);

    /**
     * 修改一条记录
     * @param shoppingCart 购物车
     * @return 结果
     */
    int update(ShoppingCart shoppingCart);

    /**
     * 删除一条记录
     * @param ids 用户
     * @return 结果
     */
    int delete(Collection<Long> ids);

    /**
     * 查询分页
     * @param shoppingCart 查询参数
     * @return 结果
     */
    List<ShoppingCart> list(ShoppingCart shoppingCart);

    /**
     * 查询一条记录
     * @param id 购物车id
     * @return 结果
     */
     ShoppingCart selectOne(Long id);
}
