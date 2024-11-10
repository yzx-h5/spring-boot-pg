package com.book.store.mapper;

import com.book.store.entity.Wallet;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface WalletMapper {

    /**
     * 插入一条记录
     * @param wallet 钱包
     * @return 结果
     */
    int insert(Wallet wallet);

    /**
     * 修改一条记录
     * @param wallet 钱包
     * @return 结果
     */
    int update(Wallet wallet);

    /**
     * 删除一条记录
     * @param ids 用户
     * @return 结果
     */
    int delete(Collection<Long> ids);

    /**
     * 查询分页
     * @param wallet 查询参数
     * @return 结果
     */
    List<Wallet> list(Wallet wallet);

    /**
     * 查询一条记录
     * @param id 钱包id
     * @return 结果
     */
     Wallet selectOne(Long id);
}
