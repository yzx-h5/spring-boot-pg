package com.book.store.service.impl;

import com.book.store.entity.Appendix;
import com.book.store.mapper.AppendixMapper;
import com.book.store.service.AppendixService;
import com.book.store.util.PageUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

@Service
public class AppendixServiceImpl implements AppendixService {

    @Resource
    private AppendixMapper appendixMapper;

    @Override
    public Appendix insert(Appendix appendix) {
        appendixMapper.insert(appendix);
        return appendix;
    }

    @Override
    public Appendix update(Appendix appendix) {
        appendixMapper.update(appendix);
        return appendix;
    }

    @Override
    public void delete(Collection<Long> ids) {
        appendixMapper.delete(ids);
    }

    @Override
    public Page<Appendix> page(Appendix appendix) {
        PageUtil.PageParam pageParam = PageUtil.getParam();
        PageHelper.startPage(pageParam.getPageNum(), pageParam.getPageSize());
        return (Page<Appendix>) appendixMapper.list(appendix);
    }

    @Override
    public List<Appendix> list(Appendix appendix) {
        return appendixMapper.list(appendix);
    }

    @Override
    public Appendix selectOne(Long id) {
        return appendixMapper.selectOne(id);
    }
}
