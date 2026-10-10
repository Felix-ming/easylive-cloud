package com.easylive.api.provider;

import com.easylive.annotation.RecordUserMessage;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.enums.SearchOrderTypeEnum;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.po.VideoInfoFile;
import com.easylive.entity.po.VideoInfoFilePost;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.query.VideoInfoFilePostQuery;
import com.easylive.entity.query.VideoInfoFileQuery;
import com.easylive.entity.query.VideoInfoPostQuery;
import com.easylive.entity.query.VideoInfoQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.VideoInfoFilePostService;
import com.easylive.service.VideoInfoFileService;
import com.easylive.service.VideoInfoPostService;
import com.easylive.service.VideoInfoService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(Constants.INNER_API_PREFIX+"/video")
public class VideoInfoApi {

    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private VideoInfoPostService videoInfoPostService;

    @Resource
    private VideoInfoFileService videoInfoFileService;

    @Resource
    private VideoInfoFilePostService videoInfoFilePostService;

    @RequestMapping("/getVideoInfoFileByFileId")
    public VideoInfoFile getVideoInfo(@RequestParam String fileId){
        return videoInfoFileService.getVideoInfoFileByFileId(fileId);
    }

    @RequestMapping("/getVideoInfoByVideoId")
    VideoInfo getVideoInfoByVideoId(@RequestParam String videoId){
        return videoInfoService.getVideoInfoByVideoId(videoId);
    }

    @RequestMapping("/updateCoinInfo")
    void updateCountInfo(@RequestParam String videoId, @RequestParam String fileId, @RequestParam Integer changeCount){
        videoInfoService.updateCountInfo(videoId, fileId,changeCount);
    }
    @RequestMapping("/getVideoInfoPostByVideoId")
    VideoInfoPost getVideoInfoPostByVideoId(@RequestParam String userId){
        return videoInfoPostService.getVideoInfoPostByVideoId(userId);
    }
    @RequestMapping("/updateDocCount")
    void updateDocCount(@RequestParam String videoId, @RequestParam SearchOrderTypeEnum searchOrderTypeEnum, @RequestParam Integer changeCount){
        videoInfoService.updateDocCount(videoId,searchOrderTypeEnum,changeCount);
    }

    @RequestMapping("admin/loadVideoList")
    public PaginationResultVO loadVideoList(@RequestBody VideoInfoPostQuery videoInfoPostQuery) {
        videoInfoPostQuery.setOrderBy("v.last_update_time desc");
        videoInfoPostQuery.setQueryCountInfo(true);
        videoInfoPostQuery.setQueryUserInfo(true);
        PaginationResultVO resultVO = videoInfoPostService.findListByPage(videoInfoPostQuery);
        return resultVO;
    }
    //审核
    @RequestMapping("admin/auditVideo")
    @RecordUserMessage(messagetype = MessageTypeEnum.SYS)
    public void auditVideo(String videoId,Integer status,String reason) throws IOException {
        this.videoInfoPostService.auditVideo(videoId,status,reason);
    }

    //推荐
    @RequestMapping("admin/recommendVideo")
    @RecordUserMessage(messagetype = MessageTypeEnum.SYS)
    public void recommendVideo(@NotEmpty String videoId) {
        this.videoInfoService.recommendVideo(videoId);
    }

    //删除
    //推荐
    @RequestMapping("admin/deleteVideo")
    @RecordUserMessage(messagetype = MessageTypeEnum.SYS)
    public void deleteVideo(@NotEmpty String videoId) {
        this.videoInfoService.deleteVideo(videoId,null);
    }

    @RequestMapping("admin/loadVideoPList")
    public List<VideoInfoFilePost> loadVideoPList(String videoId) {
        VideoInfoFilePostQuery videoInfoFilePostQuery = new VideoInfoFilePostQuery();
        videoInfoFilePostQuery.setVideoId(videoId);
        videoInfoFilePostQuery.setOrderBy("file_index asc");
        List<VideoInfoFilePost> fileList = videoInfoFilePostService.findListByParam(videoInfoFilePostQuery);
        return fileList;
    }
    @RequestMapping("/getVideoCount")
    Integer getVideoCount(@RequestBody VideoInfoQuery videoInfoPQuery){
        return videoInfoService.findCountByParam(videoInfoPQuery);
    }

    @RequestMapping("/tranferVideoFile4Db")
    void transferVideoFile4Db(@RequestParam String videoId,
                              @RequestParam String upload,
                              @RequestParam String userId,
                              @RequestBody VideoInfoFilePost videoInfoFilePost){
        videoInfoPostService.transferVideoFile4Db(videoId,upload,userId,videoInfoFilePost);
    }
}
