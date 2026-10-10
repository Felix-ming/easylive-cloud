package com.easylive.api.provider;


import com.easylive.entity.constants.Constants;
import com.easylive.entity.enums.SearchOrderTypeEnum;
import com.easylive.entity.po.UserInfo;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.query.UserInfoQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.mappers.UserInfoMapper;
import com.easylive.service.UserInfoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@RestController
@RequestMapping(Constants.INNER_API_PREFIX+"/user")
public class UserInfoApi {

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;

    @RequestMapping("/updateCoinCountInfo")
    public Integer updateCoinCountInfo(@NotEmpty String userId, @NotNull Integer count){
    	return userInfoService.updateCoinCountInfo(userId, count);
    }

    @RequestMapping("/getUserInfoByUserId")
    UserInfo getUserInfoByUserId(@RequestParam String userId){
        return userInfoService.getUserInfoByUserId(userId);
    }


    @RequestMapping("/loadUser")
    public PaginationResultVO loadUser() {
        UserInfoQuery userInfoQuery = new UserInfoQuery();
        return userInfoService.findListByPage(userInfoQuery);
    }

    @RequestMapping("/changeStatus")
    public void changeStatus(String userId,Integer status) {
        userInfoService.changeUserStatus(userId, status);
    }
}
