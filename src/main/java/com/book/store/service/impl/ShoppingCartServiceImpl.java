package com.book.store.service.impl;

import com.book.store.entity.ShoppingCart;
import com.book.store.mapper.BooksMapper;
import com.book.store.mapper.ShoppingCartMapper;
import com.book.store.service.ShoppingCartService;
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
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Resource
    private ShoppingCartMapper shoppingCartMapper;
    @Resource
    private BooksMapper booksMapper;

    @Override
    public ShoppingCart insert(ShoppingCart shoppingCart) {
        shoppingCartMapper.insert(shoppingCart);
        return shoppingCart;
    }

    @Override
    public ShoppingCart update(ShoppingCart shoppingCart) {
        shoppingCartMapper.update(shoppingCart);
        return shoppingCart;
    }

    @Override
    public void delete(Collection<Long> ids) {
        shoppingCartMapper.delete(ids);
    }

    @Override
    public Page<ShoppingCart> page(ShoppingCart shoppingCart) {
        PageUtil.PageParam pageParam = PageUtil.getParam();
        PageHelper.startPage(pageParam.getPageNum(), pageParam.getPageSize());
        Page<ShoppingCart> list = (Page<ShoppingCart>) shoppingCartMapper.list(shoppingCart);
        list.forEach(sc -> sc.setBooks(booksMapper.selectOne(sc.getBookId())));
        return list;
    }

    @Override
    public List<ShoppingCart> list(ShoppingCart shoppingCart) {
        return shoppingCartMapper.list(shoppingCart)
                .stream().map(sc -> {
                    sc.setBooks(booksMapper.selectOne(sc.getBookId()));
                    return sc;
                }).collect(Collectors.toList());
    }

    @Override
    public ShoppingCart selectOne(Long id) {
        return shoppingCartMapper.selectOne(id);
    }
}
