package com.easylive.api.consumer;


import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.UserAction;
import com.easylive.entity.query.UserActionQuery;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@FeignClient(name = Constants.SERVER_NAME_INTERACT)
public interface InteractClient {

    @RequestMapping(Constants.INNER_API_PREFIX+"/userAction/getUserActionList")
    List<UserAction> getUserActionList(@RequestBody UserActionQuery query);

    @RequestMapping(Constants.INNER_API_PREFIX+"/comment/delCommentByVideoId")
    void delCommentByVideoId(@RequestBody String videoId);

    @RequestMapping(Constants.INNER_API_PREFIX+"/danmu/delDanmuByVideoId")
    void delDanmuByVideoId(@RequestBody String videoId);
}
