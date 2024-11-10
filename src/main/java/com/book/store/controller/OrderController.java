package com.book.store.controller;

import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.entity.Order;
import com.book.store.service.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Set;
import java.util.List;

@Api(tags = "订单表")
@RestController
@RequestMapping("order")
public class OrderController {

    @Resource
    private OrderService orderService;

    @PostMapping
    @ApiOperation(value = "订单表 - 新增")
    public Response<Order> insert(@RequestBody Order entity) {
        return ResponseBuilder.builder(orderService.insert(entity));
    }

    @PatchMapping
    @ApiOperation(value = "订单表 - 修改")
    public Response<Order> update(@RequestBody Order entity) {
        return ResponseBuilder.builder(orderService.update(entity));
    }

    @DeleteMapping
    @ApiOperation(value = "订单表 - 删除")
    public Response<String> delete(@RequestParam Set<Long> ids) {
        orderService.delete(ids);
        return ResponseBuilder.ok();
    }

    @GetMapping("list")
    @ApiOperation(value = "订单表 - 列表")
    public Response<List<Order>> list(Order params) {
        return ResponseBuilder.builder(orderService.list(params));
    }

    @GetMapping("page")
    @ApiOperation(value = "订单表 - 分页")
    public Response<List<Order>> page(Order params) {
        return ResponseBuilder.builder(orderService.page(params));
    }

    @GetMapping("{id}")
    @ApiOperation(value = "订单表 - id")
    public Response<Order> page(@PathVariable Long id) {
        return ResponseBuilder.builder(orderService.selectOne(id));
    }
}