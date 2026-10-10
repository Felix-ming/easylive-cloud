package com.easylive.controller;


import com.easylive.annotation.Globallntercepter;
import com.easylive.annotation.RecordUserMessage;
import com.easylive.api.consumer.VideoClient;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.enums.CommentTopType;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.enums.UserActionTypeEnum;
import com.easylive.entity.po.UserAction;
import com.easylive.entity.po.VideoComment;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.query.UserActionQuery;
import com.easylive.entity.query.VideoCommentQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.entity.vo.VideoCommentResultVO;
import com.easylive.service.UserActionService;
import com.easylive.service.VideoCommentService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/comment")
@Validated
public class VideoCommentController extends ABaseController{

    @Resource
    private VideoClient videoClient;

    @Resource
    private UserActionService userActionService;

    @Resource
    private VideoCommentService videoCommentService;


    @RequestMapping("loadComment")
    @Globallntercepter(checkLogin = true)
    public ResponseVO loadComment(@NotEmpty String videoId,
                                  Integer pageNo,
                                  Integer orderType) {
        VideoInfo videoInfo = videoClient.getVideoInfoByVideoId(videoId);
        if(videoInfo.getInteraction()!=null&&videoInfo.getInteraction().contains(Constants.ZERO.toString()))
        {
            return getSuccessResponseVO(new ArrayList<>());
        }
        VideoCommentQuery commentQuery = new VideoCommentQuery();
        commentQuery.setVideoId(videoId);
        commentQuery.setLoadChildren(true);
        commentQuery.setPageNo(pageNo);
        commentQuery.setPageSize(PageSize.SIZE15.getSize());
        commentQuery.setpCommentId(0);
        String orderBy = orderType==null||orderType==0?"like_count desc,comment_id desc":"comment_id desc";
        commentQuery.setOrderBy(orderBy);
        //获取评论列表
        PaginationResultVO<VideoComment> commentData = videoCommentService.findListByPage(commentQuery);
        if(pageNo==null)
        {
            List<VideoComment> topCommentList = topComment(videoId);
            if(!topCommentList.isEmpty())
            {
                List<VideoComment> commentList = commentData.getList().stream().filter(item->!item.getCommentId().equals(topCommentList.get(0).getCommentId())).collect(Collectors.toList());
                commentList.addAll(0,topCommentList);
                commentData.setList(commentList);
            }
        }
        //获取用户的行为列表
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        List<UserAction> userActionList = new ArrayList<>();
        if(toKenUserInfoDto!=null)
        {
            UserActionQuery actionQuery = new UserActionQuery();
            actionQuery.setVideoId(videoId);
            actionQuery.setUserId(toKenUserInfoDto.getUserId());
            actionQuery.setActionTypeArray(new Integer[]{UserActionTypeEnum.VIDEO_LIKE.getType(),UserActionTypeEnum.COMMENT_HATE.getType(), UserActionTypeEnum.VIDEO_COIN.getType()});
            userActionList = userActionService.findListByParam(actionQuery);
        }
        VideoCommentResultVO resultVO = new VideoCommentResultVO();
        resultVO.setUserActionList(userActionList);
        resultVO.setCommentData(commentData);
        return getSuccessResponseVO(resultVO);
    }
    private List<VideoComment> topComment(String videoId)
    {
        VideoCommentQuery commentQuery = new VideoCommentQuery();
        commentQuery.setVideoId(videoId);
        commentQuery.setLoadChildren(true);
        commentQuery.setTopType(CommentTopType.TOP.getType());
        return videoCommentService.findListByParam(commentQuery);
    }
    @RequestMapping("postComment")
    @Globallntercepter(checkLogin = true)
    @RecordUserMessage(messagetype = MessageTypeEnum.COMMENT)
    public ResponseVO postComment(@NotEmpty String videoId,
                                  @NotEmpty String content,
                                  Integer replyCommentId,
                                  @Size(max = 50) String imgPath) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        VideoComment comment = new VideoComment();
        comment.setAvatar(toKenUserInfoDto.getAvatar());
        comment.setNickName(toKenUserInfoDto.getNickName());
        comment.setUserId(toKenUserInfoDto.getUserId());
        comment.setVideoId(videoId);
        comment.setContent(content);
        comment.setImgPath(imgPath);
        comment.setReplyAvatar(toKenUserInfoDto.getAvatar());
        videoCommentService.postComment(comment, replyCommentId);
        return getSuccessResponseVO(comment);
    }

    @RequestMapping("topComment")
    @Globallntercepter(checkLogin = true)
    public ResponseVO topComment(@NotNull Integer commentId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        videoCommentService.topComment(commentId,toKenUserInfoDto.getUserId());
        return getSuccessResponseVO(null);
    }
    @RequestMapping("cancelTopComment")
    @Globallntercepter(checkLogin = true)
    public ResponseVO cancelTopComment(@NotNull Integer commentId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        videoCommentService.cancelTopComment(commentId,toKenUserInfoDto.getUserId());
        return getSuccessResponseVO(null);
    }

    @RequestMapping("userDelComment")
    @Globallntercepter(checkLogin = true)
    public ResponseVO userDelComment(@NotNull Integer commentId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        videoCommentService.deleteComment(commentId,toKenUserInfoDto.getUserId());
        return getSuccessResponseVO(null);
    }


}
