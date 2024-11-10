package com.book.store.service.impl;

import com.book.store.entity.Collect;
import com.book.store.mapper.BooksMapper;
import com.book.store.mapper.CollectMapper;
import com.book.store.service.CollectService;
import com.book.store.util.PageUtil;
import com.book.store.util.ServletUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CollectServiceImpl implements CollectService {

    @Resource
    private CollectMapper collectMapper;
    @Resource
    private BooksMapper booksMapper;

    @Override
    public Collect insert(Collect collect) {
        collectMapper.insert(collect);
        return collect;
    }

    @Override
    public Collect update(Collect collect) {
        collectMapper.update(collect);
        return collect;
    }

    @Override
    public void delete(Collection<Long> ids) {
        collectMapper.delete(ids);
    }

    @Override
    public Page<Collect> page(Collect collect) {
        PageUtil.PageParam pageParam = PageUtil.getParam();
        PageHelper.startPage(pageParam.getPageNum(), pageParam.getPageSize());
        Page<Collect> list = (Page<Collect>) collectMapper.list(collect);
        list.forEach(co -> co.setBooks(booksMapper.selectOne(co.getBookId())));
        return list;
    }

    @Override
    public List<Collect> list(Collect collect) {
        return collectMapper.list(collect).stream().map(c -> {
            c.setBooks(booksMapper.selectOne(c.getBookId()));
            return c;
        }).collect(Collectors.toList());
    }

    @Override
    public Collect selectOne(Long id) {
        return collectMapper.selectOne(id);
    }
}
