package com.book.store.controller;

import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.entity.Store;
import com.book.store.service.StoreService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Set;
import java.util.List;

@Api(tags = "书店表")
@RestController
@RequestMapping("store")
public class StoreController {

    @Resource
    private StoreService storeService;

    @PostMapping
    @ApiOperation(value = "书店表 - 新增")
    public Response<Store> insert(@RequestBody Store entity) {
        return ResponseBuilder.builder(storeService.insert(entity));
    }

    @PatchMapping
    @ApiOperation(value = "书店表 - 修改")
    public Response<Store> update(@RequestBody Store entity) {
        return ResponseBuilder.builder(storeService.update(entity));
    }

    @DeleteMapping
    @ApiOperation(value = "书店表 - 删除")
    public Response<String> delete(@RequestParam Set<Long> ids) {
        storeService.delete(ids);
        return ResponseBuilder.ok();
    }

    @GetMapping("list")
    @ApiOperation(value = "书店表 - 列表")
    public Response<List<Store>> list(Store params) {
        return ResponseBuilder.builder(storeService.list(params));
    }

    @GetMapping("page")
    @ApiOperation(value = "书店表 - 分页")
    public Response<List<Store>> page(Store params) {
        return ResponseBuilder.builder(storeService.page(params));
    }

    @GetMapping("{id}")
    @ApiOperation(value = "书店表 - id")
    public Response<Store> page(@PathVariable Long id) {
        return ResponseBuilder.builder(storeService.selectOne(id));
    }
}