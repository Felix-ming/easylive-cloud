package com.easylive.controller;

import com.easylive.annotation.RecordUserMessage;
import com.easylive.api.consumer.WebClient;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.query.VideoInfoPostQuery;
import com.easylive.entity.vo.ResponseVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.io.IOException;

@RestController
@RequestMapping("/videoInfo")
@Validated
public class VideoInfoController extends ABaseController{

    @Resource
    private WebClient webClient;



    @RequestMapping("/loadVideoList")
    public ResponseVO loadVideoList(VideoInfoPostQuery videoInfoPostQuery) {
        return getSuccessResponseVO(webClient.loadVideoList(videoInfoPostQuery));
    }
    //审核
    @RequestMapping("/auditVideo")
    @RecordUserMessage(messagetype = MessageTypeEnum.SYS)
    public ResponseVO auditVideo(String videoId,Integer status,String reason) throws IOException {
        webClient.auditVideo(videoId,status,reason);
        return getSuccessResponseVO(null);
    }

    //推荐
    @RequestMapping("/recommendVideo")
    @RecordUserMessage(messagetype = MessageTypeEnum.SYS)
    public ResponseVO recommendVideo(@NotEmpty String videoId) throws IOException {
        webClient.recommendVideo(videoId);
        return getSuccessResponseVO(null);
    }

    //删除
    //推荐
    @RequestMapping("/deleteVideo")
    @RecordUserMessage(messagetype = MessageTypeEnum.SYS)
    public ResponseVO deleteVideo(@NotEmpty String videoId) throws IOException {
        webClient.deleteVideo(videoId);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/loadVideoPList")
    public ResponseVO loadVideoPList(String videoId) {
        return getSuccessResponseVO(webClient.loadVideoPList(videoId));
    }












}
