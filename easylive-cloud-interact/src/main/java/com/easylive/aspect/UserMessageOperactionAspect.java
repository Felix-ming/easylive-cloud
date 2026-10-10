package com.easylive.aspect;

import com.easylive.annotation.RecordUserMessage;
import com.easylive.component.RedisComponent;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.enums.UserActionTypeEnum;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.UserMessageService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

@Aspect
@Component
@Slf4j
public class UserMessageOperactionAspect {
    @Resource
    RedisComponent redisComponent;

    @Resource
    UserMessageService userMessageService;

    private static final String PARAMETERS_VIDEO_ID = "videoId";
    private static final String PARAMETERS_ACTION_TYPE = "actionType";
    private static final String PARAMETERS_REPLY_COMMENT_ID = "replyCommentId";
    private static final String PARAMETERS_CONTENT = "content";
    private static final String PARAMETERS_AUDIT_REJECT_REASON = "reason";

    @Around("@annotation(com.easylive.annotation.RecordUserMessage)")
    public ResponseVO interceptoDo(ProceedingJoinPoint point) throws Throwable{
        ResponseVO responseVO = (ResponseVO) point.proceed();
        Method method = ((MethodSignature) point.getSignature()).getMethod();
        RecordUserMessage recordUserMessage = method.getAnnotation(RecordUserMessage.class);
        if(recordUserMessage!=null)
        {
            saveMessage(recordUserMessage,point.getArgs(),method.getParameters());
        }
        return responseVO;
    }
    private void saveMessage(RecordUserMessage recordUserMessage, Object[] arguments, Parameter[] parameters)
    {
        String videoId = null;
        String actionType =null;
        Integer replyCommentId = null;
        String content = null;
        for(int i=0;i<parameters.length;i++)
        {
            if(PARAMETERS_VIDEO_ID.equals(parameters[i].getName()))
            {
                videoId = arguments[i].toString();
            }
            else if(PARAMETERS_ACTION_TYPE.equals(parameters[i].getName()))
            {
                actionType = arguments[i].toString();
            }
            else if(PARAMETERS_REPLY_COMMENT_ID.equals(parameters[i].getName()))
            {
                replyCommentId = (Integer) arguments[i];
            }
            else if(PARAMETERS_CONTENT.equals(parameters[i].getName()))
            {
                content = arguments[i].toString();
            }
        }
        MessageTypeEnum messageTypeEnum = recordUserMessage.messagetype();
        if(UserActionTypeEnum.VIDEO_COLLECT.getType().equals(actionType)) {
            messageTypeEnum = MessageTypeEnum.COLLECTION;
        }
        ToKenUserInfoDto toKenUserInfoDto = getTokenUserInfoDto();
        userMessageService.saveUserMessage(videoId,toKenUserInfoDto==null?null:toKenUserInfoDto.getUserId(),messageTypeEnum,content,replyCommentId);
    }

    private ToKenUserInfoDto getTokenUserInfoDto()
    {
        HttpServletRequest request = ((ServletRequestAttributes)RequestContextHolder.getRequestAttributes()).getRequest();
        String token = request.getHeader(Constants.TOKEN_WEB);
        return redisComponent.getTokenInfo(token);
    }

}
