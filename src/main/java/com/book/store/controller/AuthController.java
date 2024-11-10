package com.book.store.controller;

import com.book.store.entity.User;
import com.book.store.response.Response;
import com.book.store.response.ResponseBuilder;
import com.book.store.service.UserService;
import com.book.store.util.ServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Objects;

@Api(tags = "用户登录")
@RestController
@RequestMapping("auth")
public class AuthController {

    @Resource
    private UserService userService;

    /**
     * session过期时间（秒）
     */
    private static final int SESSION_EXPIRED_TIME_SEC = 60 * 60 * 24 * 2;

    @PostMapping("login")
    @ApiOperation(value = "登录")
    public Response<User> list(@RequestBody LoginParam param) {
        User user = new User();
        user.setUsername(param.getUsername());
        List<User> list = userService.list(user);
        Assert.notEmpty(list, "用户不存在");
        user = list.get(0);
        Assert.isTrue(Objects.equals(param.getPassword(), user.getPassword()), "密码错误");

        HttpSession session = ServletUtils.getSession();

        session.setAttribute("user", user);

        return ResponseBuilder.builder(user);
    }

    @GetMapping("logout")
    @ApiOperation(value = "退出登录")
    public Response<String> page() {
        ServletUtils.getSession().removeAttribute("user");
        return ResponseBuilder.ok();
    }

    @Data
    @ApiModel("登录参数")
    public static class LoginParam {

        @ApiModelProperty("用户名")
        private String username;

        @ApiModelProperty("用户密码")
        private String password;
    }
}
