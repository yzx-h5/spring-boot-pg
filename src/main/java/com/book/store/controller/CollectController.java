package com.book.store.controller;

import com.book.store.entity.Collect;
import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.service.CollectService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "收藏表")
@RestController
@RequestMapping("collect")
public class CollectController {

    @Resource
    private CollectService collectService;

    @PostMapping
    @ApiOperation(value = "添加收藏")
    public Response<Collect> insert(@RequestBody Collect entity) {
        Collect collect = new Collect();
        collect.setBookId(entity.getBookId());
        collect.setUid(entity.getUid());
        collect.setDeleted(false);
        Assert.state(CollectionUtils.isEmpty(collectService.list(collect)), "已经收藏过该商品");
        return ResponseBuilder.builder(collectService.insert(entity));
    }

    @PatchMapping
    @ApiOperation(value = "取消收藏", response = Boolean.class)
    public Response<Collect> update(@RequestBody Collect entity) {
        Collect collect = new Collect();
        collect.setBookId(entity.getBookId());
        collect.setUid(entity.getUid());
        List<Collect> list = collectService.list(collect);
        Assert.state(!CollectionUtils.isEmpty(list), "未收藏过该商品");
        list.get(0).setDeleted(true);
        return ResponseBuilder.builder(collectService.update(list.get(0)));
    }

    @GetMapping("list")
    @ApiOperation(value = "收藏表 - 列表")
    public Response<List<Collect>> list(Collect params) {
        return ResponseBuilder.builder(collectService.list(params));
    }

    @GetMapping("page")
    @ApiOperation(value = "收藏表 - 分页")
    public Response<List<Collect>> page(Collect params) {
        return ResponseBuilder.builder(collectService.page(params));
    }
}