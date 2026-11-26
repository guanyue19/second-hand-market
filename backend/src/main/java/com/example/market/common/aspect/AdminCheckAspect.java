package com.example.market.common.aspect;

import com.example.market.common.BizException;
import com.example.market.common.UserContext;
import com.example.market.enums.Role;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AdminCheckAspect {

    @Before("@within(com.example.market.common.annotation.RequireAdmin) || @annotation(com.example.market.common.annotation.RequireAdmin)")
    public void check() {
        Integer role = UserContext.role();
        if (role == null || role != Role.ADMIN.getCode()) {
            throw new BizException(403, "无管理员权限");
        }
    }
}
