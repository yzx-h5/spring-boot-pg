package com.book.store.mapper;

import com.book.store.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface CommentMapper {

    /**
     * 插入一条记录
     * @param comment 评论表
     * @return 结果
     */
    int insert(Comment comment);

    /**
     * 修改一条记录
     * @param comment 评论表
     * @return 结果
     */
    int update(Comment comment);

    /**
     * 删除一条记录
     * @param ids 用户
     * @return 结果
     */
    int delete(Collection<Long> ids);

    /**
     * 查询分页
     * @param comment 查询参数
     * @return 结果
     */
    List<Comment> list(Comment comment);

    /**
     * 查询一条记录
     * @param id 评论表id
     * @return 结果
     */
     Comment selectOne(Long id);
}
