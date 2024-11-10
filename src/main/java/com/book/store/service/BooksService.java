package com.book.store.service;

import com.book.store.entity.Books;
import com.github.pagehelper.Page;

import java.util.Collection;
import java.util.List;

public interface BooksService {

    /**
     * 新增书籍表
     *
     * @param books 书籍表
     * @return 保存后书籍表
     */
    Books insert(Books books);

    /**
     * 修改书籍表
     *
     * @param books 书籍表
     * @return 保存后的书籍表
     */
    Books update(Books books);

    /**
     * 删除书籍表
     *
     * @param ids ids
     */
    void delete(Collection<Long> ids);

    /**
     * 分页查询书籍表列表
     *
     * @param books 查询参数
     * @return 分页列表
     */
    Page<Books> page(Books books);

    /**
     * 查询书籍表列表
     *
     * @param books 查询参数
     * @return 列表
     */
    List<Books> list(Books books);

    /**
     * 通过查询书籍表
     *
     * @param id 书籍表id
     * @return 书籍表
     */
    Books selectOne(Long id);
}
