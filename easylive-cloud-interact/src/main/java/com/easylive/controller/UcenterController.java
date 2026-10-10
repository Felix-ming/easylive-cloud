package com.easylive.controller;


import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.query.VideoCommentQuery;
import com.easylive.entity.query.VideoDanmuQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.VideoCommentService;
import com.easylive.service.VideoDanmuService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/ucenter")
@Validated
@Slf4j
public class UcenterController extends ABaseController{
    @Resource
    private VideoCommentService videoCommentService;

    @Resource
    private VideoDanmuService videoDanmuService;


    @RequestMapping("/loadComment")
    public ResponseVO loadComment(String videoId,Integer pageNo){
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        VideoCommentQuery commentQuery = new VideoCommentQuery();
        commentQuery.setVideoId(videoId);
        commentQuery.setVideoUserId(toKenUserInfoDto.getUserId());
        commentQuery.setPageSize(pageNo);
        commentQuery.setOrderBy("comment_id desc");
        commentQuery.setQueryVideoInfo(true);
        PaginationResultVO resultVO = videoCommentService.findListByPage(commentQuery);
        return getSuccessResponseVO(resultVO);
    }
    @RequestMapping("/loadDanmu")
    public ResponseVO loadDanmu(String videoId,Integer pageNo)
    {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        VideoDanmuQuery danmuQuery = new VideoDanmuQuery();
        danmuQuery.setVideoId(videoId);
        danmuQuery.setVideoUserId(toKenUserInfoDto.getUserId());
        danmuQuery.setOrderBy("danmu_id asc");
        danmuQuery.setPageNo(pageNo);
        danmuQuery.setQueryVideoInfo(true);
        PaginationResultVO resultVO = videoDanmuService.findListByPage(danmuQuery);
        return getSuccessResponseVO(resultVO);
    }

    @RequestMapping("delDanmu")
    public ResponseVO delDanmu(@NotNull Integer danmuId)
    {
        videoDanmuService.deleteDanmu(getToKenUserInfoDto().getUserId(),danmuId);
        return getSuccessResponseVO(null);
    }
}
