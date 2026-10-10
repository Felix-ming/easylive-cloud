package com.easylive.task;


import com.easylive.component.RedisComponent;
import com.easylive.component.TransferFileComponent;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.VideoInfoFilePost;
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
    private TransferFileComponent transferFileComponent;
    @PostConstruct
    public void consumTrasnferFileQueue(){
        executorService.execute(()->{
            while(true){
                try{
                    VideoInfoFilePost videoInfoFile = (VideoInfoFilePost)redisComponent.getFileFromTransferQueue();
                    if(videoInfoFile==null){
                        Thread.sleep(1500);
                        continue;
                    }
                    transferFileComponent.transferVideoFile(videoInfoFile);
                }catch (Exception e){
                    log.error("获取转码文件队列信息失败",e);

                }
            }
        });
    }


//    @PostConstruct
//    public void consumTrasnferFileQueue(){
//        executorService.execute(()->{
//            while(true){
//                try{
//                    VideoInfoFilePost videoInfoFile = (VideoInfoFilePost)redisComponent.getFileFromTransferQueue();
//                    if(videoInfoFile==null){
//                        Thread.sleep(1500);
//                    }
//                    videoInfoPostService.transferVideoFile(videoInfoFile);
//                }catch (Exception e){
//                    log.error("获取转码文件队列信息失败",e);
//
//                }
//            }
//        });
//    }



}
