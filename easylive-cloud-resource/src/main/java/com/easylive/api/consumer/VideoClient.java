package com.easylive.api.consumer;


import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.VideoInfoFile;
import com.easylive.entity.po.VideoInfoFilePost;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = Constants.SERVER_NAME_WEB)
public interface VideoClient {

    @RequestMapping(Constants.INNER_API_PREFIX+"/video/getVideoInfoFileByFileId")
    VideoInfoFile getVideoInfoFileByFileId(@RequestParam String fileId);

    @RequestMapping(Constants.INNER_API_PREFIX+"/video/tranferVideoFile4Db")
    void transferVideoFile4Db(@RequestParam String videoId,
                              @RequestParam String upload,
                              @RequestParam String userId,
                              @RequestBody VideoInfoFilePost videoInfoFilePost);
}
