package com.easylive.controller;


import com.easylive.annotation.Globallntercepter;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.query.VideoPlayHistoryQuery;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.StatisticsInfoService;
import com.easylive.service.VideoPlayHistoryService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/history")
@Slf4j
public class VideoPlayHistoryController extends ABaseController{

    @Resource
    private VideoPlayHistoryService videoPlayHistoryService;

    @Resource
    private StatisticsInfoService statisticsInfoService;

    @RequestMapping("loadHistory")
    @Globallntercepter(checkLogin = true)
    public ResponseVO loadHistory(Integer pageNo) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        VideoPlayHistoryQuery historyQuery = new VideoPlayHistoryQuery();
        historyQuery.setUserId(toKenUserInfoDto.getUserId());
        historyQuery.setOrderBy("last_update_time desc");
        historyQuery.setPageNo(pageNo);
        historyQuery.setQueryVideoDetail(true);
        return getSuccessResponseVO(videoPlayHistoryService.findListByPage(historyQuery));
    }

    @RequestMapping("/cleanHistory")
    @Globallntercepter(checkLogin = true)
    public ResponseVO cleanHistory() {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        VideoPlayHistoryQuery historyQuery = new VideoPlayHistoryQuery();
        historyQuery.setUserId(toKenUserInfoDto.getUserId());
        videoPlayHistoryService.deleteByParam(historyQuery);
        return getSuccessResponseVO(null);
    }
    @RequestMapping("/delHistory")
    @Globallntercepter(checkLogin = true)
    public ResponseVO delHistory(@NotNull String videoId) {
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        VideoPlayHistoryQuery historyQuery = new VideoPlayHistoryQuery();

        historyQuery.setUserId(toKenUserInfoDto.getUserId());
        videoPlayHistoryService.deleteVideoPlayHistoryByUserIdAndVideoId(toKenUserInfoDto.getUserId(),videoId);
        return getSuccessResponseVO(null);
    }
    @RequestMapping("/test")
    public ResponseVO test()
    {
        statisticsInfoService.statisticsData();
        return getSuccessResponseVO(null);
    }
}
