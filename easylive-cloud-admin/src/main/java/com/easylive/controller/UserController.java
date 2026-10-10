package com.easylive.controller;


import com.easylive.api.consumer.WebClient;
import com.easylive.entity.vo.ResponseVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/user")
@Validated
public class UserController extends ABaseController{

    @Resource
    WebClient webClient;
    @RequestMapping("/loadUser")
    public ResponseVO loadUser() {
        return getSuccessResponseVO(webClient.loadUser());
    }

    @RequestMapping("/changeStatus")
    public ResponseVO changeStatus(String userId,Integer status) {
        webClient.changeStatus(userId, status);
        return getSuccessResponseVO(null);
    }

}
