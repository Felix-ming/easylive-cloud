package com.easylive.controller;


import com.easylive.annotation.RecordUserMessage;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.po.UserAction;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.UserActionService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;


@RestController
@RequestMapping("userAction")
@Validated
public class UserActionController extends ABaseController{
    @Resource
    private UserActionService userActionService;
    @RequestMapping("/doAction")
    @RecordUserMessage(messagetype = MessageTypeEnum.LIKE)
    public ResponseVO doAction(@NotEmpty String videoId, @NotNull Integer actionType, @Max(2) @Min(1) Integer actionCount, Integer commentId){
        UserAction userAction = new UserAction();
        userAction.setVideoId(videoId);
        userAction.setActionCount(actionCount);
        userAction.setUserId(getToKenUserInfoDto().getUserId());
        userAction.setActionType(actionType);
        actionCount = actionCount==null? Constants.ONE:actionCount;
        commentId = commentId==null? Constants.ZERO:commentId;
        userAction.setCommentId(commentId);
        userAction.setActionCount(actionCount);
        userActionService.saveAction(userAction);
        return getSuccessResponseVO(null);
    }
}
