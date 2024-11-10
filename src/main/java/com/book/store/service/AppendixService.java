package com.book.store.service;

import com.book.store.entity.Appendix;
import com.github.pagehelper.Page;

import java.util.Collection;
import java.util.List;

public interface AppendixService {

    /**
     * 新增附件表
     *
     * @param appendix 附件表
     * @return 保存后附件表
     */
    Appendix insert(Appendix appendix);

    /**
     * 修改附件表
     *
     * @param appendix 附件表
     * @return 保存后的附件表
     */
    Appendix update(Appendix appendix);

    /**
     * 删除附件表
     *
     * @param ids ids
     */
    void delete(Collection<Long> ids);

    /**
     * 分页查询附件表列表
     *
     * @param appendix 查询参数
     * @return 分页列表
     */
    Page<Appendix> page(Appendix appendix);

    /**
     * 查询附件表列表
     *
     * @param appendix 查询参数
     * @return 列表
     */
    List<Appendix> list(Appendix appendix);

    /**
     * 通过查询附件表
     *
     * @param id 附件表id
     * @return 附件表
     */
    Appendix selectOne(Long id);
}
