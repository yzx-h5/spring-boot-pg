package com.book.store.controller;

import com.book.store.entity.Appendix;
import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.service.FileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

/**
 * 文件服务
 */
@Api(tags = "文件服务")
@RestController
@RequestMapping(value = "file")
public class FileController {

    @Resource
    private FileService fileService;

    @PostMapping(value = "upload")
    @ApiOperation(value = "文件上传")
    public Response<List<Appendix>> upload(MultipartFile[] files) throws IOException {
        return ResponseBuilder.builder(fileService.upload(files));
    }

    @GetMapping("preview/{id}")
    @ApiOperation(value = "图片预览")
    public void preview(@PathVariable Long id) throws IOException {
        fileService.preview(id);
    }

    @GetMapping(value = "download")
    @ApiOperation(value = "文件下载")
    public void download(Long id) throws IOException {
        fileService.download(id);
    }
}
