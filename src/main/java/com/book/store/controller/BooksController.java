package com.book.store.controller;

import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.entity.Books;
import com.book.store.service.BooksService;
import com.github.pagehelper.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Set;
import java.util.List;

@Api(tags = "书籍表")
@RestController
@RequestMapping("books")
public class BooksController {

    @Resource
    private BooksService booksService;

    @PostMapping
    @ApiOperation(value = "书籍表 - 新增")
    public Response<Books> insert(@RequestBody Books entity) {
        return ResponseBuilder.builder(booksService.insert(entity));
    }

    @PatchMapping
    @ApiOperation(value = "书籍表 - 修改")
    public Response<Books> update(@RequestBody Books entity) {
        return ResponseBuilder.builder(booksService.update(entity));
    }

    @DeleteMapping
    @ApiOperation(value = "书籍表 - 删除")
    public Response<String> delete(@RequestParam Set<Long> ids) {
        booksService.delete(ids);
        return ResponseBuilder.ok();
    }

    @GetMapping("list")
    @ApiOperation(value = "书籍表 - 列表")
    public Response<List<Books>> list(Books params) {
        return ResponseBuilder.builder(booksService.list(params));
    }

    @GetMapping("page")
    @ApiOperation(value = "书籍表 - 分页")
    public Response<List<Books>> page(Books params) {
        Page<Books> page = booksService.page(params);
        return ResponseBuilder.builder(page);
    }

    @GetMapping("{id}")
    @ApiOperation(value = "书籍表 - id")
    public Response<Books> one(@PathVariable Long id) {
        return ResponseBuilder.builder(booksService.selectOne(id));
    }
}