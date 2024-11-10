package com.book.store.mapper;

import com.book.store.entity.Store;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface StoreMapper {

    /**
     * 插入一条记录
     * @param store 书店表
     * @return 结果
     */
    int insert(Store store);

    /**
     * 修改一条记录
     * @param store 书店表
     * @return 结果
     */
    int update(Store store);

    /**
     * 删除一条记录
     * @param ids 用户
     * @return 结果
     */
    int delete(Collection<Long> ids);

    /**
     * 查询分页
     * @param store 查询参数
     * @return 结果
     */
    List<Store> list(Store store);

    /**
     * 查询一条记录
     * @param id 书店表id
     * @return 结果
     */
     Store selectOne(Long id);
}
