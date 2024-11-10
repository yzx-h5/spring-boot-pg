package com.book.store.config;

import com.book.store.entity.User;
import com.book.store.util.ServletUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.regex.Pattern;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    private static final String[] regex = {
            "/auth/login",
            ".*html",
            ".*css",
            ".*js",
            ".*ico",
            ".*json",
            ".*txt",
            ".*error",
            "/swagger-resources.*"};
    private static final Pattern[] pattens = new Pattern[regex.length];

    static {
        for (int i = 0; i < regex.length; i++) {
            pattens[i] = Pattern.compile(regex[i]);
        }
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();
        for (Pattern pattern : pattens) {
            if (pattern.matcher(requestURI).matches()) {
                return true;
            }
        }
        User user = (User) ServletUtils.getSession().getAttribute("user");
        if (user != null) {
            Thread.sleep(300);
            return true;
        }
        return true;
//        throw new AuthException("登录状态失效");
    }
}
