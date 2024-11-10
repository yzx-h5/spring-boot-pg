package com.book.store.mapper;

import com.book.store.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface UserMapper {

    /**
     * 插入一条记录
     * @param user 用户表
     * @return 结果
     */
    int insert(User user);

    /**
     * 修改一条记录
     * @param user 用户表
     * @return 结果
     */
    int update(User user);

    /**
     * 删除一条记录
     * @param ids 用户
     * @return 结果
     */
    int delete(Collection<Long> ids);

    /**
     * 查询分页
     * @param user 查询参数
     * @return 结果
     */
    List<User> list(User user);

    /**
     * 查询一条记录
     * @param id 用户表id
     * @return 结果
     */
     User selectOne(Long id);
}
