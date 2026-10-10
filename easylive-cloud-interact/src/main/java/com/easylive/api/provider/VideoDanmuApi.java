package com.easylive.api.provider;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.query.VideoDanmuQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.VideoDanmuService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;


@RequestMapping(Constants.INNER_API_PREFIX+"/danmu")
@RestController
public class VideoDanmuApi {

    @Resource
    private VideoDanmuService videoDanmuService;

    @RequestMapping("admin/loadDanmu")
    public PaginationResultVO loadDanmu(@NotNull Integer pageNo, String videoNameFuzzy) {
        VideoDanmuQuery danmuQuery = new VideoDanmuQuery();
        danmuQuery.setPageNo(pageNo);
        danmuQuery.setOrderBy("danmu_id desc");
        danmuQuery.setQueryVideoInfo(true);
        danmuQuery.setVideoNameFuzzy(videoNameFuzzy);
        PaginationResultVO resultVO = videoDanmuService.findListByPage(danmuQuery);
        return resultVO;
    }
    @RequestMapping("admin/delDanmu")
    public void delDanmu(@NotNull Integer danmuId) {
        videoDanmuService.deleteDanmu(null,danmuId);
    }

    @RequestMapping("/delDanmuByVideoId")
    void delDanmuByVideoId(@RequestBody String videoId){
        VideoDanmuQuery danmuQuery = new VideoDanmuQuery();
        danmuQuery.setVideoId(videoId);
        videoDanmuService.deleteByParam(danmuQuery);
    }
}
