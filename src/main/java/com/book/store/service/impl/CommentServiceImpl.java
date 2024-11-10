package com.book.store.service.impl;

import com.book.store.entity.Comment;
import com.book.store.mapper.CommentMapper;
import com.book.store.service.CommentService;
import com.book.store.util.PageUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Resource
    private CommentMapper commentMapper;

    @Override
    public Comment insert(Comment comment) {
        commentMapper.insert(comment);
        return comment;
    }

    @Override
    public Comment update(Comment comment) {
        commentMapper.update(comment);
        return comment;
    }

    @Override
    public void delete(Collection<Long> ids) {
        commentMapper.delete(ids);
    }

    @Override
    public Page<Comment> page(Comment comment) {
        PageUtil.PageParam pageParam = PageUtil.getParam();
        PageHelper.startPage(pageParam.getPageNum(), pageParam.getPageSize());
        return (Page<Comment>) commentMapper.list(comment);
    }

    @Override
    public List<Comment> list(Comment comment) {
        return commentMapper.list(comment);
    }

    @Override
    public Comment selectOne(Long id) {
        return commentMapper.selectOne(id);
    }
}
