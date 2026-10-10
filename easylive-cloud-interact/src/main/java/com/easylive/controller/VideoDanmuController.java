package com.easylive.controller;


import com.easylive.annotation.Globallntercepter;
import com.easylive.api.consumer.VideoClient;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.VideoDanmu;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.query.VideoDanmuQuery;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.VideoDanmuService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Date;

@RestController
@RequestMapping("/danmu")
public class VideoDanmuController extends ABaseController{

    @Resource
    private VideoDanmuService videoDanmuService;


    @Resource
    private VideoClient videoClient;


    //发布弹幕
    @RequestMapping("/postDanmu")
    @Globallntercepter(checkLogin = true)
    public ResponseVO postDanmu(@NotEmpty String videoId,
                                @NotEmpty String fileId,
                                @NotEmpty @Size(max=200) String text,
                                @NotEmpty Integer mode,  //弹幕展示的位置
                                @NotEmpty String color,
                                @NotNull Integer time
                                )
    {
        VideoDanmu videoDanmu = new VideoDanmu();
        videoDanmu.setVideoId(videoId);
        videoDanmu.setColor(color);
        videoDanmu.setFileId(fileId);
        videoDanmu.setMode(mode);
        videoDanmu.setText(text);
        videoDanmu.setTime(time);
        videoDanmu.setUserId(getToKenUserInfoDto().getUserId());
        videoDanmu.setPostTime(new Date());
        videoDanmuService.saveVideoDanmu(videoDanmu);
        return getSuccessResponseVO(null);
    }
    @RequestMapping("/loadDanmu")
    public ResponseVO loadDanmu(@NotEmpty String videoId,@NotEmpty String fileId)
    {
        VideoInfo videoInfo = videoClient.getVideoInfoByVideoId(videoId);
        if(videoInfo.getInteraction()!=null&&videoInfo.getInteraction().equals(Constants.ONE.toString()))
        {
            return getSuccessResponseVO(new ArrayList<>());
        }
        VideoDanmuQuery videoDanmuQuery = new VideoDanmuQuery();
        videoDanmuQuery.setVideoId(videoId);
        videoDanmuQuery.setFileId(fileId);
        videoDanmuQuery.setOrderBy("danmu_id asc");
        return getSuccessResponseVO(videoDanmuService.findListByParam(videoDanmuQuery));
    }
}
