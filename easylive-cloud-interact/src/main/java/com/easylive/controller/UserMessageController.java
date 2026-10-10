package com.easylive.controller;

import com.easylive.annotation.Globallntercepter;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.dto.UserMessageCountDto;
import com.easylive.entity.enums.MessageReadTypeEnum;
import com.easylive.entity.po.UserMessage;
import com.easylive.entity.query.UserMessageQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.UserMessageService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/message")
public class UserMessageController extends ABaseController{

    @Resource
    private UserMessageService userMessageService;

    @RequestMapping("/getNoReadCount")
    @Globallntercepter(checkLogin = true)
    public ResponseVO getNoReadCount(@NotEmpty String userId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        UserMessageQuery param = new UserMessageQuery();
        param.setUserId(toKenUserInfoDto.getUserId());
        param.setReadType(MessageReadTypeEnum.NO_READ.getType());
        Integer count = userMessageService.findCountByParam(param);
        return getSuccessResponseVO(count);
    }
    @RequestMapping("/getNoReadCountGroup")
    @Globallntercepter(checkLogin = true)
    public ResponseVO getReadCountGroup(@NotEmpty String userId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        List<UserMessageCountDto> datalist = userMessageService.getMesssageTypeNoReadCount(toKenUserInfoDto.getUserId());
        return getSuccessResponseVO(datalist);
    }

    @RequestMapping("/readAll")
    @Globallntercepter(checkLogin = true)
    public ResponseVO readAll(Integer messageType) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        UserMessageQuery userMessageQuery = new UserMessageQuery();
        userMessageQuery.setUserId(toKenUserInfoDto.getUserId());
        userMessageQuery.setMessageType(messageType);
        UserMessage userMessage = new UserMessage();
        userMessage.setReadType(MessageReadTypeEnum.READ.getType());
        userMessageService.updateByParam(userMessage,userMessageQuery);
        return getSuccessResponseVO(null);
    }
    @RequestMapping("/loadMessage")
    @Globallntercepter(checkLogin = true)
    public ResponseVO loadMessage(@NotNull Integer messageType,Integer pageNo) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        UserMessageQuery userMessageQuery = new UserMessageQuery();
        userMessageQuery.setUserId(toKenUserInfoDto.getUserId());
        userMessageQuery.setMessageType(messageType);
        userMessageQuery.setPageNo(pageNo);
        userMessageQuery.setOrderBy("message_id desc");
        PaginationResultVO resultVO = userMessageService.findListByPage(userMessageQuery);
        return getSuccessResponseVO(resultVO);
    }
    @RequestMapping("/delMessage")
    @Globallntercepter(checkLogin = true)
    public ResponseVO delMessage(@NotNull Integer messageId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        UserMessageQuery userMessageQuery = new UserMessageQuery();
        userMessageQuery.setUserId(toKenUserInfoDto.getUserId());
        userMessageQuery.setMessageId(messageId);
        userMessageService.deleteByParam(userMessageQuery);
        return getSuccessResponseVO(null);
    }


}
