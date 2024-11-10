package com.book.store.controller;

import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.entity.User;
import com.book.store.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Set;
import java.util.List;

@Api(tags = "用户表")
@RestController
@RequestMapping("user")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping
    @ApiOperation(value = "用户表 - 新增")
    public Response<User> insert(@RequestBody User entity) {
        return ResponseBuilder.builder(userService.insert(entity));
    }

    @PatchMapping
    @ApiOperation(value = "用户表 - 修改")
    public Response<User> update(@RequestBody User entity) {
        return ResponseBuilder.builder(userService.update(entity));
    }

    @DeleteMapping
    @ApiOperation(value = "用户表 - 删除")
    public Response<String> delete(@RequestParam Set<Long> ids) {
        userService.delete(ids);
        return ResponseBuilder.ok();
    }

    @GetMapping("list")
    @ApiOperation(value = "用户表 - 列表")
    public Response<List<User>> list(User params) {
        return ResponseBuilder.builder(userService.list(params));
    }

    @GetMapping("page")
    @ApiOperation(value = "用户表 - 分页")
    public Response<List<User>> page(User params) {
        return ResponseBuilder.builder(userService.page(params));
    }

    @GetMapping("{id}")
    @ApiOperation(value = "用户表 - id")
    public Response<User> page(@PathVariable Long id) {
        return ResponseBuilder.builder(userService.selectOne(id));
    }
}