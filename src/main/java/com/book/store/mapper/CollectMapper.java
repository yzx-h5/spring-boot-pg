package com.book.store.mapper;

import com.book.store.entity.Collect;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface CollectMapper {

    /**
     * 插入一条记录
     * @param collect 收藏表
     * @return 结果
     */
    int insert(Collect collect);

    /**
     * 修改一条记录
     * @param collect 收藏表
     * @return 结果
     */
    int update(Collect collect);

    /**
     * 删除一条记录
     * @param ids 用户
     * @return 结果
     */
    int delete(Collection<Long> ids);

    /**
     * 查询分页
     * @param collect 查询参数
     * @return 结果
     */
    List<Collect> list(Collect collect);

    /**
     * 查询一条记录
     * @param id 收藏表id
     * @return 结果
     */
     Collect selectOne(Long id);
}
