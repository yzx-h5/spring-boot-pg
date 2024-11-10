package com.book.store.mapper;

import com.book.store.entity.Appendix;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface AppendixMapper {

    /**
     * 插入一条记录
     * @param appendix 附件表
     * @return 结果
     */
    int insert(Appendix appendix);

    /**
     * 修改一条记录
     * @param appendix 附件表
     * @return 结果
     */
    int update(Appendix appendix);

    /**
     * 删除一条记录
     * @param ids 用户
     * @return 结果
     */
    int delete(Collection<Long> ids);

    /**
     * 查询分页
     * @param appendix 查询参数
     * @return 结果
     */
    List<Appendix> list(Appendix appendix);

    /**
     * 查询一条记录
     * @param id 附件表id
     * @return 结果
     */
     Appendix selectOne(Long id);
}
