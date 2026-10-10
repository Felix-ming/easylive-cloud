package com.easylive.controller;

import com.easylive.api.consumer.InteractClient;

import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/interact")
public class InteractController extends ABaseController{
    @Resource
    private InteractClient interactClient;

    @RequestMapping("/loadComment")
    public ResponseVO loadComment(Integer pageNo,String videoNameFuzzy) {
        PaginationResultVO resultVO = interactClient.loadComment(pageNo, videoNameFuzzy);
        return getSuccessResponseVO(resultVO);
    }

    @RequestMapping("/delComment")
    public ResponseVO delComment(@NotNull Integer commentId) {
        interactClient.delComment(commentId);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/loadDanmu")
    public ResponseVO loadDanmu(@NotNull Integer pageNo,String videoNameFuzzy) {
        PaginationResultVO resultVO = interactClient.loadDanmu(pageNo, videoNameFuzzy);
        return getSuccessResponseVO(resultVO);
    }
    @RequestMapping("/delDanmu")
    public ResponseVO delDanmu(@NotNull Integer danmuId) {
        interactClient.delDanmu(danmuId);
        return getSuccessResponseVO(null);
    }
}
