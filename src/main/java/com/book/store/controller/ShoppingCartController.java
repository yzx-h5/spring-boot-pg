package com.book.store.controller;

import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.entity.ShoppingCart;
import com.book.store.service.ShoppingCartService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Set;
import java.util.List;

@Api(tags = "购物车")
@RestController
@RequestMapping("shopping_cart")
public class ShoppingCartController {

    @Resource
    private ShoppingCartService shoppingCartService;

    @PostMapping
    @ApiOperation(value = "购物车 - ")
    public Response<ShoppingCart> insert(@RequestBody ShoppingCart entity) {
        return ResponseBuilder.builder(shoppingCartService.insert(entity));
    }

    @PatchMapping
    @ApiOperation(value = "购物车 - 修改")
    public Response<ShoppingCart> update(@RequestBody ShoppingCart entity) {
        return ResponseBuilder.builder(shoppingCartService.update(entity));
    }

    @DeleteMapping
    @ApiOperation(value = "购物车 - 删除")
    public Response<String> delete(@RequestParam Set<Long> ids) {
        shoppingCartService.delete(ids);
        return ResponseBuilder.ok();
    }

    @GetMapping("list")
    @ApiOperation(value = "购物车 - 列表")
    public Response<List<ShoppingCart>> list(ShoppingCart params) {
        return ResponseBuilder.builder(shoppingCartService.list(params));
    }

    @GetMapping("page")
    @ApiOperation(value = "购物车 - 分页")
    public Response<List<ShoppingCart>> page(ShoppingCart params) {
        return ResponseBuilder.builder(shoppingCartService.page(params));
    }

    @GetMapping("{id}")
    @ApiOperation(value = "购物车 - id")
    public Response<ShoppingCart> page(@PathVariable Long id) {
        return ResponseBuilder.builder(shoppingCartService.selectOne(id));
    }
}