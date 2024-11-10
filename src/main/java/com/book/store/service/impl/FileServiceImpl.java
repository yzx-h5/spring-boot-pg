package com.book.store.service.impl;

import com.book.store.entity.Appendix;
import com.book.store.mapper.AppendixMapper;
import com.book.store.service.FileService;
import com.book.store.util.ServletUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

import static java.nio.charset.StandardCharsets.ISO_8859_1;
import static java.nio.charset.StandardCharsets.UTF_8;

@Service
public class FileServiceImpl implements FileService {

    @Resource
    private AppendixMapper appendixMapper;
    private static final String savePath = System.getProperty("user.dir") + File.separator + "book_store" + File.separator + "file";
    private static final String[] IMAGE_TYPE = {"bmp", "jpg", "jpeg", "png", "tif", "gif", "pcx", "tga", "exif", "fpx", "svg", "psd", "cdr", "pcd", "dxf", "ufo", "eps", "ai", "raw", "WMF", "webp", "avif", "apng"};

    @Override
    public List<Appendix> upload(MultipartFile[] files) throws IOException {
        Assert.notEmpty(files, "文件上传不能未空");
        List<Appendix> appendices = new ArrayList<>();
        for (MultipartFile upFile : files) {
            InputStream is = upFile.getInputStream();
            String filename = upFile.getOriginalFilename();
            File file = new File(savePath, System.currentTimeMillis()
                    + filename.substring(filename.lastIndexOf(".")));
            file.getParentFile().mkdirs();
            FileOutputStream os = new FileOutputStream(file);
            int read;
            byte[] bytes = new byte[1024];

            while ((read = is.read(bytes)) != -1) {
                os.write(bytes, 0, read);
            }
            Appendix appendix = new Appendix();
            appendix.setFileName(upFile.getOriginalFilename());
            appendix.setFilePath(file.getPath());
            appendixMapper.insert(appendix);
            appendices.add(appendix);
        }
        return appendices;
    }

    @Override
    public void preview(Long id) throws IOException {
        Appendix appendix = appendixMapper.selectOne(id);
        String fileName = appendix.getFileName();
        String suffix = fileName.substring(fileName.lastIndexOf(".") + 1);
        boolean flag = false;
        for (String s : IMAGE_TYPE) {
            if ((flag = s.equals(suffix))) {
                break;
            }
        }
        Assert.state(flag, "文件是不支持预览类型");
        HttpServletResponse response = ServletUtils.getResponse();
        response.setContentType("image/" + suffix);
        ServletOutputStream os = null;
        FileInputStream fi = null;
        try {
            os = response.getOutputStream();
            File file = new File(appendix.getFilePath());
            fi = new FileInputStream(file);
            int read;
            byte[] bytes = new byte[1024];

            while ((read = fi.read(bytes)) != -1) {
                os.write(bytes, 0, read);
            }
        } finally {
            if (os != null) {
                os.close();
            }
            if (fi != null) {
                fi.close();
            }
        }

    }

    @Override
    public void download(Long id) throws IOException {
        Appendix appendix = appendixMapper.selectOne(id);
        HttpServletResponse response = ServletUtils.getResponse();
        response.setContentType("application/octet-stream");
        String header = "attachment;filename=" + appendix.getFileName();
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, new String(header.getBytes(UTF_8), ISO_8859_1));
        ServletOutputStream os = null;
        FileInputStream fi = null;
        try {
            os = response.getOutputStream();
            File file = new File(appendix.getFilePath());
            fi = new FileInputStream(file);
            int read;
            byte[] bytes = new byte[1024];

            while ((read = fi.read(bytes)) != -1) {
                os.write(bytes, 0, read);
            }
        } finally {
            if (os != null) {
                os.close();
            }
            if (fi != null) {
                fi.close();
            }
        }
    }
}
