package com.book.store.controller;

import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.entity.Wallet;
import com.book.store.service.WalletService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Set;
import java.util.List;

@Api(tags = "钱包")
@RestController
@RequestMapping("wallet")
public class WalletController {

    @Resource
    private WalletService walletService;

    @PostMapping
    @ApiOperation(value = "钱包 - 新增")
    public Response<Wallet> insert(@RequestBody Wallet entity) {
        return ResponseBuilder.builder(walletService.insert(entity));
    }

    @PatchMapping
    @ApiOperation(value = "钱包 - 修改")
    public Response<Wallet> update(@RequestBody Wallet entity) {
        return ResponseBuilder.builder(walletService.update(entity));
    }

    @DeleteMapping
    @ApiOperation(value = "钱包 - 删除")
    public Response<String> delete(@RequestParam Set<Long> ids) {
        walletService.delete(ids);
        return ResponseBuilder.ok();
    }

    @GetMapping("list")
    @ApiOperation(value = "钱包 - 列表")
    public Response<List<Wallet>> list(Wallet params) {
        return ResponseBuilder.builder(walletService.list(params));
    }

    @GetMapping("page")
    @ApiOperation(value = "钱包 - 分页")
    public Response<List<Wallet>> page(Wallet params) {
        return ResponseBuilder.builder(walletService.page(params));
    }

    @GetMapping("{id}")
    @ApiOperation(value = "钱包 - id")
    public Response<Wallet> page(@PathVariable Long id) {
        return ResponseBuilder.builder(walletService.selectOne(id));
    }
}