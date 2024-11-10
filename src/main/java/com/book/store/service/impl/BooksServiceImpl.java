package com.book.store.service.impl;

import com.book.store.entity.Books;
import com.book.store.mapper.BooksMapper;
import com.book.store.service.BooksService;
import com.book.store.util.PageUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

@Service
public class BooksServiceImpl implements BooksService {

    @Resource
    private BooksMapper booksMapper;

    @Override
    public Books insert(Books books) {
        booksMapper.insert(books);
        return books;
    }

    @Override
    public Books update(Books books) {
        booksMapper.update(books);
        return books;
    }

    @Override
    public void delete(Collection<Long> ids) {
        booksMapper.delete(ids);
    }

    @Override
    public Page<Books> page(Books books) {
        PageUtil.PageParam pageParam = PageUtil.getParam();
        PageHelper.startPage(pageParam.getPageNum(), pageParam.getPageSize());
        List<Books> list = booksMapper.list(books);
        return (Page<Books>) list;
    }

    @Override
    public List<Books> list(Books books) {
        return booksMapper.list(books);
    }

    @Override
    public Books selectOne(Long id) {
        return booksMapper.selectOne(id);
    }
}
