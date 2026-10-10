package com.easylive.controller;


import com.easylive.api.consumer.CategoryClient;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


@RestController
public class TestController {
    @Resource
    private  ServletWebServerApplicationContext applicationContext;


    @Resource
    private CategoryClient categoryClient;


    //返回端口
    @RequestMapping("/")
    public String index() {
        //返回端口
        return "端口：" + applicationContext.getWebServer().getPort();
    }
}
