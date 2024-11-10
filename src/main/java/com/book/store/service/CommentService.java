package com.book.store.service;

import com.book.store.entity.Comment;
import com.github.pagehelper.Page;

import java.util.Collection;
import java.util.List;

public interface CommentService {

    /**
     * 新增评论表
     *
     * @param comment 评论表
     * @return 保存后评论表
     */
    Comment insert(Comment comment);

    /**
     * 修改评论表
     *
     * @param comment 评论表
     * @return 保存后的评论表
     */
    Comment update(Comment comment);

    /**
     * 删除评论表
     *
     * @param ids ids
     */
    void delete(Collection<Long> ids);

    /**
     * 分页查询评论表列表
     *
     * @param comment 查询参数
     * @return 分页列表
     */
    Page<Comment> page(Comment comment);

    /**
     * 查询评论表列表
     *
     * @param comment 查询参数
     * @return 列表
     */
    List<Comment> list(Comment comment);

    /**
     * 通过查询评论表
     *
     * @param id 评论表id
     * @return 评论表
     */
    Comment selectOne(Long id);
}
