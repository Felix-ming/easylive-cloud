package com.easylive.controller;


import com.easylive.annotation.Globallntercepter;
import com.easylive.api.consumer.InteractClient;
import com.easylive.component.EsSearchCompoent;
import com.easylive.component.RedisComponent;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.enums.*;
import com.easylive.entity.po.UserAction;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.po.VideoInfoFile;
import com.easylive.entity.query.UserActionQuery;
import com.easylive.entity.query.VideoInfoFileQuery;
import com.easylive.entity.query.VideoInfoQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.entity.vo.VideoInfoResultVO;
import com.easylive.exception.BusinessException;
import com.easylive.redis.RedisUtils;
//import com.easylive.service.UserActionService;
import com.easylive.service.VideoInfoFileService;
import com.easylive.service.VideoInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RequestMapping("/video")
@Validated
@RestController
public class VideoController extends ABaseController{

    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private InteractClient interactClient;
    @Resource
    private VideoInfoFileService videoInfoFileService;
    @Autowired
    private RedisComponent redisComponent;
    @Autowired
    private EsSearchCompoent esSearchCompoent;
    @Autowired
    private RedisUtils redisUtils;

    @RequestMapping("loadRecommendVideo")
    public ResponseVO loadRecomendVideo()
    {
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        videoInfoQuery.setQueryUserInfo(true);
        videoInfoQuery.setOrderBy("create_time desc");
        videoInfoQuery.setRecommendType(VideoRecommendTypeEnum.RECOMMEND.getType());
        List<VideoInfo> recommendVideoList = videoInfoService.findListByParam(videoInfoQuery);
        return getSuccessResponseVO(recommendVideoList);
    }


    @RequestMapping("/loadVideo")
    public ResponseVO loadVideo(Integer pCategoryId, Integer categoryId, Integer pageNo)
    {
        VideoInfoQuery videoInfoQuery  = new VideoInfoQuery();
        videoInfoQuery.setCategoryId(categoryId);
        videoInfoQuery.setpCategoryId(pCategoryId);
        videoInfoQuery.setPageNo(pageNo);
        videoInfoQuery.setQueryUserInfo(true);
        videoInfoQuery.setOrderBy("create_time desc");
        videoInfoQuery.setRecommendType(VideoRecommendTypeEnum.NO_RECOMMEND.getType());
        PaginationResultVO<VideoInfo> resultVO = videoInfoService.findListByPage(videoInfoQuery);
        return getSuccessResponseVO(resultVO);
    }
    @RequestMapping("/getVideoInfo")
    @Globallntercepter(checkLogin = true)
    public ResponseVO getVideoInfo(@NotEmpty String videoId)
    {
        VideoInfo videoInfo = videoInfoService.getVideoInfoByVideoId(videoId);
        if(videoInfo==null)
        {
            throw new BusinessException(ResponseCodeEnum.CODE_404);
        }
        //TODO 获取用户行为 点赞投币收藏
        List<UserAction> userActionList = new ArrayList<>();
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        if(toKenUserInfoDto!=null)
        {
            UserActionQuery actionQuery = new UserActionQuery();
            actionQuery.setVideoId(videoId);
            actionQuery.setUserId(toKenUserInfoDto.getUserId());
            actionQuery.setActionTypeArray(new Integer[]{UserActionTypeEnum.VIDEO_LIKE.getType(),UserActionTypeEnum.VIDEO_COLLECT.getType(),UserActionTypeEnum.VIDEO_COIN.getType()});
//            userActionList = userActionService.findListByParam(actionQuery);
            userActionList = interactClient.getUserActionList(actionQuery);
        }

        VideoInfoResultVO resultVO = new VideoInfoResultVO(videoInfo,userActionList);
        return getSuccessResponseVO(resultVO);
    }

    @RequestMapping("/loadVideoPList")
    public ResponseVO loadVideoPList(@NotEmpty String videoId)
    {
        VideoInfoFileQuery videoInfoFileQuery = new VideoInfoFileQuery();
        videoInfoFileQuery.setVideoId(videoId);
        videoInfoFileQuery.setOrderBy("file_index asc");
        List<VideoInfoFile> fileList = videoInfoFileService.findListByParam(videoInfoFileQuery);
        return getSuccessResponseVO(fileList);
    }
    @RequestMapping("/reportVideoPlayOnline")
    public ResponseVO reportVideoPlayOnline(@NotEmpty String fileId,@NotEmpty String deviceId)
    {
        return getSuccessResponseVO(redisComponent.reportVideoPlayOnline(fileId,deviceId));
    }


    @RequestMapping("/getVideoRecommend")
    public ResponseVO getVideoRecommend(@NotEmpty String keyword, @NotEmpty String videoId)
    {
        List<VideoInfo> videoInfoList = esSearchCompoent.search(false,keyword, SearchOrderTypeEnum.VIDEO_PLAY.getType(),1,PageSize.SIZE10.getSize()).getList();
        videoInfoList = videoInfoList.stream().filter(item->!item.getVideoId().equals(videoId)).collect(Collectors.toList());
        return getSuccessResponseVO(videoInfoList);
    }
    @RequestMapping("/search")
    public ResponseVO search(String keyword,Integer orderType,Integer pageNo)
    {   //TODO 记录搜索热词
        redisComponent.addKeywordCount(keyword);
        PaginationResultVO resultVO = esSearchCompoent.search(true,keyword,orderType,pageNo, PageSize.SIZE30.getSize());
        return getSuccessResponseVO(resultVO);
    }

    @RequestMapping("/getSearchKeywordTop")
    public ResponseVO getSearchKeywordTop()
    {
        List<String> keywordList = redisComponent.getKeywordList(10);
        return getSuccessResponseVO(keywordList);
    }
    @RequestMapping("/loadHotVideoList")
    public ResponseVO loadHotVideoList(Integer pageNo)
    {
        // 用消息队列处理
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        videoInfoQuery.setOrderBy("play_count desc");
        videoInfoQuery.setPageNo(pageNo);
        videoInfoQuery.setQueryUserInfo(true);
        videoInfoQuery.setLastPlayHour(Constants.HOUR_24);
        PaginationResultVO resultVO = videoInfoService.findListByPage(videoInfoQuery);
        return getSuccessResponseVO(resultVO);
    }

//    @RequestMapping("/reportVideoPlayOnline")
//    public ResponseVO reportVideoPlayOnline(@NotEmpty String fileId,@NotEmpty String deviceId)
//    {
//
//        return getSuccessResponseVO(fileList);
//    }

}
