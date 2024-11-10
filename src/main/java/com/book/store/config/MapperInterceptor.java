package com.book.store.config;

import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.*;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Date;

@Component
@Intercepts({@Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class}),})
public class MapperInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        Object parameter = args[1];

        try {
            Class<?> aClass = parameter.getClass();
            Method getId = aClass.getMethod("getId");
            Long id = (Long) getId.invoke(parameter);
            if (id == null) {
                Method setCreateTime = aClass.getMethod("setCreateTime", Date.class);
                Method setCreateUserId = aClass.getMethod("setCreateUserId", Long.class);
                Method setDeleted = aClass.getMethod("setDeleted", Boolean.class);
                setDeleted.invoke(parameter, false);
                setCreateTime.invoke(parameter, new Date());
            } else {
                Method setUpdateTime = aClass.getMethod("setUpdateTime", Date.class);
                Method setUpdateUserId = aClass.getMethod("setUpdateUserId", Long.class);
                setUpdateTime.invoke(parameter, new Date());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        if (target instanceof Executor) {
            return Plugin.wrap(target, this);
        }
        return target;
    }
}
