package com.book.store.response;

import com.github.pagehelper.Page;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PageResponse<T> extends Response<List<T>> {

    private int pageNum;
    private int pageSize;
    private long totalPage;
    private long total;

    public PageResponse(int pageNum, int pageSize, long totalPage, long total, List<T> data) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.totalPage = totalPage;
        this.total = total;
        super.setData(data);
    }
}
