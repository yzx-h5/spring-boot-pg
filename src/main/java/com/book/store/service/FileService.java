package com.book.store.service;

import com.book.store.entity.Appendix;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface FileService {

    List<Appendix> upload(MultipartFile[] files) throws IOException;

    void preview(Long id) throws IOException;

    void download(Long id) throws IOException;
}
