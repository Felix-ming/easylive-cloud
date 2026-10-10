package com.easylive.controller;

import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.entity.enums.VideoStatusEnum;
import com.easylive.entity.po.VideoInfoFilePost;
import com.easylive.entity.po.VideoInfoPost;

import com.easylive.entity.query.VideoInfoFilePostQuery;
import com.easylive.entity.query.VideoInfoPostQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.entity.vo.VideoPostEditInfoVo;
import com.easylive.entity.vo.VideoStatusCountInfoVO;
import com.easylive.exception.BusinessException;
import com.easylive.service.VideoInfoFileService;
import com.easylive.service.VideoInfoPostService;
import com.easylive.service.VideoInfoService;

import com.easylive.service.impl.VideoInfoFilePostServiceImpl;
import com.easylive.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@RestController
@RequestMapping("/ucenter")
@Validated
@Slf4j
public class UcenterVideoPostController extends ABaseController{
    @Resource
    private VideoInfoPostService videoInfoPostService;

    @Resource
    private VideoInfoFileService videoInfoFileService;

    @Resource
    private VideoInfoService videoInfoService;
    @Resource
    private VideoInfoFilePostServiceImpl videoInfoFilePostService;


    @RequestMapping("postVideo")
    public ResponseVO postVideo(String videoId,
                                @NotEmpty String videoCover,
                                @NotEmpty @Size(max=100)String videoName,//封面
                                @NotNull Integer pCategoryId,//标题名称
                                Integer categoryId,//分类id （自制，转载）
                                @NotNull Integer postType,//类型
                                @NotEmpty @Size(max=300) String tags,//标签
                                @Size(max=2000) String introduction,//简介
                                @Size(max=3)String interaction,//互动
                                @NotEmpty String uploadFileList){
        ToKenUserInfoDto toKenUserInfoDto =getToKenUserInfoDto();
        List<VideoInfoFilePost> filePostList = JsonUtils.convertJsonArray2List(uploadFileList,VideoInfoFilePost.class);
        VideoInfoPost videoInfo = new VideoInfoPost();
        videoInfo.setVideoId(videoId);
        videoInfo.setVideoName(videoName);
        videoInfo.setVideoCover(videoCover);
        videoInfo.setpCategoryId(pCategoryId);
        videoInfo.setCategoryId(categoryId);
        videoInfo.setPostType(postType);
        videoInfo.setTags(tags);
        videoInfo.setIntroduction(introduction);
        videoInfo.setInteraction(interaction);
        videoInfo.setUserId(toKenUserInfoDto.getUserId());
        videoInfoPostService.saveVideoInfo(videoInfo,filePostList);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("loadVideoList")
    public ResponseVO loadVideoList(Integer status,Integer pageNo,String videoNameFuzzy){
        ToKenUserInfoDto toKenUserInfoDto =getToKenUserInfoDto();
        VideoInfoPostQuery videoInfoQuery = new VideoInfoPostQuery();
        videoInfoQuery.setUserId(toKenUserInfoDto.getUserId());
        videoInfoQuery.setOrderBy("v.create_time desc");
        videoInfoQuery.setPageNo(pageNo);
        if(status!=null){
            if(status==-1)
            {
                videoInfoQuery.setExcludeStatusArray(new Integer[]{VideoStatusEnum.STATUS3.getStatus(),VideoStatusEnum.STATUS4.getStatus()});
            }
            else{
                videoInfoQuery.setStatus(status);
            }
        }
        videoInfoQuery.setVideoName(videoNameFuzzy);
        //TODO
        videoInfoQuery.setQueryCountInfo(true);
        PaginationResultVO resultVO = videoInfoPostService.findListByPage(videoInfoQuery);
        return getSuccessResponseVO(resultVO);
    }

    @RequestMapping("getVideoCountInfo")
    public ResponseVO getVideoCountInfo(){
        ToKenUserInfoDto toKenUserInfoDto =getToKenUserInfoDto();
        VideoInfoPostQuery videoInfoPostQuery = new VideoInfoPostQuery();
        videoInfoPostQuery.setUserId(toKenUserInfoDto.getUserId());
        videoInfoPostQuery.setStatus(VideoStatusEnum.STATUS3.getStatus());
        Integer auditPassCount = videoInfoPostService.findCountByParam(videoInfoPostQuery);
        videoInfoPostQuery.setStatus(VideoStatusEnum.STATUS4.getStatus());
        Integer auditFailCount = videoInfoPostService.findCountByParam(videoInfoPostQuery);
        videoInfoPostQuery.setStatus(null);
        videoInfoPostQuery.setExcludeStatusArray(new Integer[]{VideoStatusEnum.STATUS3.getStatus(),VideoStatusEnum.STATUS4.getStatus()});
        Integer inProgress = videoInfoPostService.findCountByParam(videoInfoPostQuery);
        VideoStatusCountInfoVO videoStatusCountInfoVO = new VideoStatusCountInfoVO();
        videoStatusCountInfoVO.setAuditPassCount(auditPassCount);
        videoStatusCountInfoVO.setAuditFailCount(auditFailCount);
        videoStatusCountInfoVO.setInProgress(inProgress);
        return getSuccessResponseVO(videoStatusCountInfoVO);
    }

    @RequestMapping("/getVideoByVideoId")
    public ResponseVO getVideoByVideoId(@NotEmpty String videoId){
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        VideoInfoPost videoInfoPost = videoInfoPostService.getVideoInfoPostByVideoId(videoId);
        if(videoInfoPost==null||!videoInfoPost.getUserId().equals(toKenUserInfoDto.getUserId()))
        {
            throw new BusinessException(ResponseCodeEnum.CODE_404);
        }
        VideoInfoFilePostQuery videoInfoFilePostQuery = new VideoInfoFilePostQuery();
        videoInfoFilePostQuery.setVideoId(videoId);
        videoInfoFilePostQuery.setOrderBy("file_index asc");
        List<VideoInfoFilePost> videoInfoFilePostList = videoInfoFilePostService.findListByParam(videoInfoFilePostQuery);
        VideoPostEditInfoVo vo = new VideoPostEditInfoVo();
        vo.setVideoInfo(videoInfoPost);
        vo.setVideoInfoFileList(videoInfoFilePostList);
        return getSuccessResponseVO(vo);
    }

    @RequestMapping("saveVideoInteraction")
    public ResponseVO saveVideoInteraction(@NotEmpty String videoId,@NotEmpty String interaction){
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        videoInfoService.changeInteration(toKenUserInfoDto.getUserId(),videoId,interaction);
        return getSuccessResponseVO(null);
    }
    @RequestMapping("/deleteVideo")
    public ResponseVO deleteVideo(@NotEmpty String videoId){
        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        videoInfoService.deleteVideo(videoId,toKenUserInfoDto.getUserId());
        return getSuccessResponseVO(null);
    }



//    @RequestMapping("/delComment")
//    public ResponseVO delComment(@NotNull Integer commentId)
//    {
//        videoCommentService.deleteComment(commentId,getToKenUserInfoDto().getUserId());
//        return getSuccessResponseVO(null);
//    }
//
//
//    @RequestMapping("/loadDanmu")
//    public ResponseVO loadDanmu(String videoId,Integer pageNo)
//    {
//       ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
//        VideoDanmuQuery danmuQuery = new VideoDanmuQuery();
//        danmuQuery.setVideoId(videoId);
//        danmuQuery.setVideoUserId(toKenUserInfoDto.getUserId());
//        danmuQuery.setOrderBy("danmu_id asc");
//        danmuQuery.setPageNo(pageNo);
//        danmuQuery.setQueryVideoInfo(true);
//        PaginationResultVO resultVO = videoDanmuService.findListByPage(danmuQuery);
//        return getSuccessResponseVO(resultVO);
//    }
//
//    @RequestMapping("delDanmu")
//    public ResponseVO delDanmu(@NotNull Integer danmuId)
//    {
//        videoDanmuService.deleteDanmu(getToKenUserInfoDto().getUserId(),danmuId);
//        return getSuccessResponseVO(null);
//    }
}
