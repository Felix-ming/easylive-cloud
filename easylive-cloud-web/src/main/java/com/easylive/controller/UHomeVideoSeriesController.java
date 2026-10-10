package com.easylive.controller;


import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.entity.po.UserVideoSeries;
import com.easylive.entity.po.UserVideoSeriesVideo;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.query.UserVideoSeriesQuery;
import com.easylive.entity.query.UserVideoSeriesVideoQuery;
import com.easylive.entity.query.VideoInfoQuery;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.entity.vo.UserVideoSeriesDetailVO;
import com.easylive.exception.BusinessException;
import com.easylive.service.UserVideoSeriesService;
import com.easylive.service.UserVideoSeriesVideoService;
import com.easylive.service.VideoInfoService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/uhome/series")
@Validated
public class UHomeVideoSeriesController extends ABaseController{
    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private UserVideoSeriesService userVideoSeriesService;

    @Resource
    private UserVideoSeriesVideoService userVideoSeriesVideoService;


    @RequestMapping("/loadVideoSeries")
    public ResponseVO loadVideoSeries(@NotEmpty String userId) {
        List<UserVideoSeries> videoSeries = userVideoSeriesService.getUserAllSeries(userId);
        return getSuccessResponseVO(videoSeries);
    }

    @RequestMapping("/saveVideoSeries")
    public ResponseVO saveVideoSeries(
                                      Integer seriesId,
                                      @NotEmpty @Size String seriesName,
                                      @Size(max=200) String seriesDescription,
                                      String videoIds) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        UserVideoSeries userVideoSeries = new UserVideoSeries();
        userVideoSeries.setUserId(toKenUserInfoDto.getUserId());
        userVideoSeries.setSeriesName(seriesName);
        userVideoSeries.setSeriesId(seriesId);
        userVideoSeries.setSeriesDescription(seriesDescription);
        this.userVideoSeriesService.saveUserVideoSeries(userVideoSeries,videoIds);
        return getSuccessResponseVO(null);
    }
    //展示所有视频
    @RequestMapping("loadAllVideo")
    public ResponseVO loadAllVideo(Integer seriesId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        VideoInfoQuery infoQuery = new VideoInfoQuery();
        if(seriesId!=null)
        {
            UserVideoSeriesVideoQuery videoSeriesVideoQuery = new UserVideoSeriesVideoQuery();
            videoSeriesVideoQuery.setSeriesId(seriesId);
            videoSeriesVideoQuery.setUserId(toKenUserInfoDto.getUserId());
            List<UserVideoSeriesVideo> seriesVideoList= userVideoSeriesVideoService.findListByParam(videoSeriesVideoQuery);
            List<String> videoIdList = seriesVideoList.stream().map(item->item.getVideoId()).collect(Collectors.toList());
            infoQuery.setExcludeVideoIdArray(videoIdList);
        }
        infoQuery.setUserId(toKenUserInfoDto.getUserId());
        infoQuery.setQueryUserInfo(true);
        List<VideoInfo> videoInfoList = videoInfoService.findListByParam(infoQuery);
        return getSuccessResponseVO(videoInfoList);
    }
    //获取视频详情
    @RequestMapping("getVideoSeriesDetail")
    public ResponseVO getVideoSeriesDetail(@NotNull Integer seriesId) {

        UserVideoSeries userVideoSeries = userVideoSeriesService.getUserVideoSeriesBySeriesId(seriesId);
        if(userVideoSeries==null)
        {
            throw new BusinessException(ResponseCodeEnum.CODE_404);
        }
        UserVideoSeriesVideoQuery videoSeriesVideoQuery = new UserVideoSeriesVideoQuery();
        videoSeriesVideoQuery.setSeriesId(seriesId);
        videoSeriesVideoQuery.setOrderBy("sort asc");
        videoSeriesVideoQuery.setQueryVideoInfo(true);
        List<UserVideoSeriesVideo> videoInfoList = userVideoSeriesVideoService.findListByParam(videoSeriesVideoQuery);
        return getSuccessResponseVO(new UserVideoSeriesDetailVO(userVideoSeries,videoInfoList));
    }

    @RequestMapping("saveSeriesVideo")
    public ResponseVO saveSeriesVideo(@NotNull Integer seriesId,@NotEmpty String videoIds) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        this.userVideoSeriesService.saveSeriesVideo(toKenUserInfoDto.getUserId(),seriesId,videoIds);
        return getSuccessResponseVO(null);
    }


    //删视频
    @RequestMapping("delSeriesVideo")
    public ResponseVO delSeriesVideo(@NotNull Integer seriesId,@NotEmpty String videoId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        this.userVideoSeriesService.delSeriesVideo(toKenUserInfoDto.getUserId(),seriesId,videoId);
        return getSuccessResponseVO(null);
    }

   //删集合
    @RequestMapping("delVideoSeries")
    public ResponseVO delVideoSeries(@NotNull Integer seriesId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        this.userVideoSeriesService.delVideoSeries(toKenUserInfoDto.getUserId(),seriesId);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("changeVideoSeriesSort")
    public ResponseVO changeVideoSeriesSort(@NotNull String seriesIds) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        this.userVideoSeriesService.changeVideoSeriesSort(toKenUserInfoDto.getUserId(),seriesIds);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/loadVideoSeriesWithVideo")
    public ResponseVO loadVideoSeriesWithVideo(@NotNull String userId){
        UserVideoSeriesQuery query = new UserVideoSeriesQuery();
        query.setUserId(userId);
        query.setOrderBy("sort asc");
        List<UserVideoSeries> videoSeries = userVideoSeriesService.findListWithVideoList(query);
        return getSuccessResponseVO(videoSeries);

    }



}
