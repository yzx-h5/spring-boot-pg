package com.book.store.service.impl;

import com.book.store.entity.User;
import com.book.store.mapper.UserMapper;
import com.book.store.service.UserService;
import com.book.store.util.PageUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Override
    public User insert(User user) {
        userMapper.insert(user);
        return user;
    }

    @Override
    public User update(User user) {
        userMapper.update(user);
        return user;
    }

    @Override
    public void delete(Collection<Long> ids) {
        userMapper.delete(ids);
    }

    @Override
    public Page<User> page(User user) {
        PageUtil.PageParam pageParam = PageUtil.getParam();
        PageHelper.startPage(pageParam.getPageNum(), pageParam.getPageSize());
        return (Page<User>) userMapper.list(user);
    }

    @Override
    public List<User> list(User user) {
        return userMapper.list(user);
    }

    @Override
    public User selectOne(Long id) {
        return userMapper.selectOne(id);
    }
}
