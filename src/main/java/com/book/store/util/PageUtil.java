package com.book.store.util;

import lombok.Getter;
import lombok.Setter;

import javax.servlet.http.HttpServletRequest;

public class PageUtil {

    private static final PageParam defaultPage = new PageParam(1, 10);

    public static PageParam getParam() {
        try {
            HttpServletRequest request = ServletUtils.getRequest();
            String str1 = request.getParameter("pageNum");
            String str2 = request.getParameter("pageSize");
            int pageNum = Integer.parseInt(str1);
            int pageSize = Integer.parseInt(str2);
            return new PageParam(pageNum, pageSize);
        } catch (Exception e) {
            return defaultPage;
        }
    }

    @Getter
    @Setter
    public static class PageParam {
        private int pageSize;
        private int pageNum;

        PageParam(int pageNum, int pageSize) {
            if (pageNum < 1) {
                pageNum = 1;
            }
            if (pageSize < 1) {
                pageSize = 10;
            }
            this.pageNum = pageNum;
            this.pageSize = pageSize;
        }
    }
}
