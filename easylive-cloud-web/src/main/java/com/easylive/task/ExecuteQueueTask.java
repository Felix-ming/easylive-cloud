package com.easylive.task;


import com.easylive.component.EsSearchCompoent;
import com.easylive.component.RedisComponent;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.VideoPlayInfoDto;
import com.easylive.entity.enums.SearchOrderTypeEnum;
import com.easylive.entity.po.VideoInfoFilePost;
import com.easylive.service.VideoInfoPostService;
import com.easylive.service.VideoInfoService;
import com.easylive.service.VideoPlayHistoryService;
import com.easylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
@Slf4j
public class ExecuteQueueTask {
    private ExecutorService executorService = Executors.newFixedThreadPool(Constants.LENGTH_2);

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private VideoInfoService videoInfoService;
    @Resource
    private VideoPlayHistoryService videoPlayHistoryService;
    @Resource
    private EsSearchCompoent esSearchCompoent;




    // 本来应该在播放视频的接口中启动异步线程处理，当访问量大的时，1.异步线程不够可能会有问题 2.服务挂了就寄了
    @PostConstruct
    public void consumVideoPlayQueue(){
        executorService.execute(()->{
            while(true){
                try{
                    VideoPlayInfoDto videoPlayInfoDto = redisComponent.getVideoPlayFromVideoPlayQueue();
                    if(videoPlayInfoDto==null)
                    {
                        Thread.sleep(1500);
                        continue;
                    }
                    //更新播放数
                    videoInfoService.addReadCount(videoPlayInfoDto.getVideoId());
                    if(!StringTools.isEmpty(videoPlayInfoDto.getUserId()))
                    {
                        //TODO 记录历史
                        if(!StringTools.isEmpty(videoPlayInfoDto.getUserId()))
                        {
                            videoPlayHistoryService.saveHistory(videoPlayInfoDto.getUserId(),videoPlayInfoDto.getVideoId(),videoPlayInfoDto.getFileIndex());
                        }
                    }
                    // 按天记录视频播放
                    redisComponent.recordVideoPlayCount(videoPlayInfoDto.getVideoId());

                    // 更新es 播放数量
                    esSearchCompoent.updateDocCount(videoPlayInfoDto.getVideoId(), SearchOrderTypeEnum.VIDEO_PLAY.getField(), 1);
                }catch (Exception e){
                    log.error("获取视频播放队列信息失败",e);
                }
            }
        });
    }
}
