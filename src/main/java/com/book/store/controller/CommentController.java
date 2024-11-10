package com.book.store.controller;

import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.entity.Comment;
import com.book.store.service.CommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Set;
import java.util.List;

@Api(tags = "评论表")
@RestController
@RequestMapping("comment")
public class CommentController {

    @Resource
    private CommentService commentService;

    @PostMapping
    @ApiOperation(value = "评论表 - 新增")
    public Response<Comment> insert(@RequestBody Comment entity) {
        return ResponseBuilder.builder(commentService.insert(entity));
    }

    @PatchMapping
    @ApiOperation(value = "评论表 - 修改")
    public Response<Comment> update(@RequestBody Comment entity) {
        return ResponseBuilder.builder(commentService.update(entity));
    }

    @DeleteMapping
    @ApiOperation(value = "评论表 - 删除")
    public Response<String> delete(@RequestParam Set<Long> ids) {
        commentService.delete(ids);
        return ResponseBuilder.ok();
    }

    @GetMapping("list")
    @ApiOperation(value = "评论表 - 列表")
    public Response<List<Comment>> list(Comment params) {
        return ResponseBuilder.builder(commentService.list(params));
    }

    @GetMapping("page")
    @ApiOperation(value = "评论表 - 分页")
    public Response<List<Comment>> page(Comment params) {
        return ResponseBuilder.builder(commentService.page(params));
    }

    @GetMapping("{id}")
    @ApiOperation(value = "评论表 - id")
    public Response<Comment> page(@PathVariable Long id) {
        return ResponseBuilder.builder(commentService.selectOne(id));
    }
}