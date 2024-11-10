package com.book.store.mapper;

import com.book.store.entity.Books;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface BooksMapper {

    /**
     * 插入一条记录
     * @param books 书籍表
     * @return 结果
     */
    int insert(Books books);

    /**
     * 修改一条记录
     * @param books 书籍表
     * @return 结果
     */
    int update(Books books);

    /**
     * 删除一条记录
     * @param ids 用户
     * @return 结果
     */
    int delete(Collection<Long> ids);

    /**
     * 查询分页
     * @param books 查询参数
     * @return 结果
     */
    List<Books> list(Books books);

    /**
     * 查询一条记录
     * @param id 书籍表id
     * @return 结果
     */
     Books selectOne(Long id);
}
