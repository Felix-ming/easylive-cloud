package com.easylive.api.provider;


import com.easylive.entity.constants.Constants;
import com.easylive.entity.query.VideoCommentQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.service.VideoCommentService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

@RequestMapping(Constants.INNER_API_PREFIX+"/comment")
@RestController
public class VideoCommentApi {

    @Resource
    private VideoCommentService videoCommentService;

    @RequestMapping("/admin/loadComment")
    public PaginationResultVO loadComment(Integer pageNo,String videoNameFuzzy) {
        VideoCommentQuery videoCommentQuery = new VideoCommentQuery();
        videoCommentQuery.setPageNo(pageNo);
        videoCommentQuery.setOrderBy("comment_id desc");
        videoCommentQuery.setQueryVideoInfo(true);
        videoCommentQuery.setVideoNameFuzzy(videoNameFuzzy);
        PaginationResultVO resultVO = videoCommentService.findListByPage(videoCommentQuery);
        return resultVO;
    }
    @RequestMapping("/admin/delComment")
    public void delComment(@NotNull Integer commentId) {
        videoCommentService.deleteComment(commentId,null);
    }

    @RequestMapping("/delCommentByVideoId")
    void delCommentByVideoId(@RequestBody String videoId){
        VideoCommentQuery videoCommentQuery = new VideoCommentQuery();
        videoCommentQuery.setVideoId(videoId);
        videoCommentService.deleteByParam(videoCommentQuery);
    }

}
