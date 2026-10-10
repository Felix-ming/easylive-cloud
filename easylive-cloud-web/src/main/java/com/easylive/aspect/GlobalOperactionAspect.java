package com.easylive.aspect;

import com.easylive.annotation.Globallntercepter;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.exception.BusinessException;
import com.easylive.redis.RedisUtils;
import com.easylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

@Aspect
@Component
@Slf4j
public class GlobalOperactionAspect {

    @Resource
    RedisUtils redisUtils;

    public GlobalOperactionAspect(RedisUtils redisUtils) {
    }

    @Before("@annotation(com.easylive.annotation.Globallntercepter)")
    public void interceptoDo(JoinPoint point)
    {
        Method method = ((MethodSignature)point.getSignature()).getMethod();
        Globallntercepter interceptor = method.getAnnotation(Globallntercepter.class);
        if(null==interceptor)
        {
            return;
        }
        if(interceptor.checkLogin())
        {
            checkLogin();
        }
    }

    private void checkLogin()
    {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String token = request.getHeader(Constants.TOKEN_WEB);
        if(StringTools.isEmpty(token))
        {
            throw new BusinessException(ResponseCodeEnum.CODE_901);
        }
        ToKenUserInfoDto toKenUserInfoDto = (ToKenUserInfoDto) redisUtils.get(Constants.REDIS_KEY_TOKEN_WEB+token);
        if(toKenUserInfoDto==null)
        {
            throw new BusinessException(ResponseCodeEnum.CODE_901);
        }
    }
}
