package com.book.store.service.impl;

import com.book.store.entity.Order;
import com.book.store.mapper.BooksMapper;
import com.book.store.mapper.OrderMapper;
import com.book.store.service.OrderService;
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
public class OrderServiceImpl implements OrderService {

    @Resource
    private OrderMapper orderMapper;
    @Resource
    private BooksMapper booksMapper;
    private static final String ORDER_NO = "ZQSW-DD%s";

    @Override
    public Order insert(Order order) {
        order.setOrderNo(String.format(ORDER_NO, System.currentTimeMillis()));
        order.setOrderStatus(0);
        orderMapper.insert(order);
        return order;
    }

    @Override
    public Order update(Order order) {
        orderMapper.update(order);
        return order;
    }

    @Override
    public void delete(Collection<Long> ids) {
        orderMapper.delete(ids);
    }

    @Override
    public Page<Order> page(Order order) {
        PageUtil.PageParam pageParam = PageUtil.getParam();
        PageHelper.startPage(pageParam.getPageNum(), pageParam.getPageSize());
        Page<Order> list = (Page<Order>) orderMapper.list(order);
        list.forEach(o -> o.setBooks(booksMapper.selectOne(o.getBookId())));
        return list;
    }

    @Override
    public List<Order> list(Order order) {
        return orderMapper.list(order).stream().map(o -> {
            o.setBooks(booksMapper.selectOne(o.getBookId()));
            return o;
        }).collect(Collectors.toList());
    }

    @Override
    public Order selectOne(Long id) {
        Order order = orderMapper.selectOne(id);
        order.setBooks(booksMapper.selectOne(order.getBookId()));
        return order;
    }
}
