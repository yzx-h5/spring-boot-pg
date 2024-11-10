package com.book.store.service.impl;

import com.book.store.entity.Wallet;
import com.book.store.mapper.WalletMapper;
import com.book.store.service.WalletService;
import com.book.store.util.PageUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

@Service
public class WalletServiceImpl implements WalletService {

    @Resource
    private WalletMapper walletMapper;

    @Override
    public Wallet insert(Wallet wallet) {
        walletMapper.insert(wallet);
        return wallet;
    }

    @Override
    public Wallet update(Wallet wallet) {
        walletMapper.update(wallet);
        return wallet;
    }

    @Override
    public void delete(Collection<Long> ids) {
        walletMapper.delete(ids);
    }

    @Override
    public Page<Wallet> page(Wallet wallet) {
        PageUtil.PageParam pageParam = PageUtil.getParam();
        PageHelper.startPage(pageParam.getPageNum(), pageParam.getPageSize());
        return (Page<Wallet>) walletMapper.list(wallet);
    }

    @Override
    public List<Wallet> list(Wallet wallet) {
        return walletMapper.list(wallet);
    }

    @Override
    public Wallet selectOne(Long id) {
        return walletMapper.selectOne(id);
    }
}
