package com.easylive.api.consumer;


import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.StatisticsInfo;
import com.easylive.entity.po.VideoInfoFilePost;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.query.VideoInfoPostQuery;
import com.easylive.entity.query.VideoInfoQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = Constants.SERVER_NAME_WEB)
public interface WebClient {

    @RequestMapping(Constants.INNER_API_PREFIX + "/statistics/admin/getActualTimeStatisticsInfo")
    Map getActualTimeStatisticsInfo();

    @RequestMapping(Constants.INNER_API_PREFIX + "/statistics/admin/getWeekStatisticsInfo")
    List<StatisticsInfo> getWeekStatisticsInfo(@RequestParam Integer dataType);

    //审核
    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/auditVideo")
    void auditVideo(@RequestParam String videoId, @RequestParam Integer status, @RequestParam String reason);


    //推荐
    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/recommendVideo")
    void recommendVideo(@RequestParam String videoId);

    //删除
    //推荐
    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/deleteVideo")
    void deleteVideo(@RequestParam String videoId);

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/loadVideoList")
    PaginationResultVO loadVideoList(@RequestBody VideoInfoPostQuery videoInfoPostQuery);

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/loadVideoPList")
    List<VideoInfoFilePost> loadVideoPList(@RequestParam String videoId);

    @RequestMapping(Constants.INNER_API_PREFIX + "/user/loadUser")
    PaginationResultVO loadUser();

    @RequestMapping(Constants.INNER_API_PREFIX + "/user/changeStatus")
    void changeStatus(@RequestParam String userId, @RequestParam Integer status);

    @RequestMapping(Constants.INNER_API_PREFIX+"/video/getVideoCount")
    Integer getVideoCount(@RequestBody VideoInfoQuery videoInfoPQuery);
}