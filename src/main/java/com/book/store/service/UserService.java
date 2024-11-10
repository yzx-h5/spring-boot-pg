package com.book.store.service;

import com.book.store.entity.User;
import com.github.pagehelper.Page;

import java.util.Collection;
import java.util.List;

public interface UserService {

    /**
     * 新增用户表
     *
     * @param user 用户表
     * @return 保存后用户表
     */
    User insert(User user);

    /**
     * 修改用户表
     *
     * @param user 用户表
     * @return 保存后的用户表
     */
    User update(User user);

    /**
     * 删除用户表
     *
     * @param ids ids
     */
    void delete(Collection<Long> ids);

    /**
     * 分页查询用户表列表
     *
     * @param user 查询参数
     * @return 分页列表
     */
    Page<User> page(User user);

    /**
     * 查询用户表列表
     *
     * @param user 查询参数
     * @return 列表
     */
    List<User> list(User user);

    /**
     * 通过查询用户表
     *
     * @param id 用户表id
     * @return 用户表
     */
    User selectOne(Long id);
}
