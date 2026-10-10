package com.easylive.controller;


import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.enums.VideoOrderTypeEnum;
import com.easylive.entity.po.UserInfo;
import com.easylive.entity.query.UserFocusQuery;
import com.easylive.entity.query.VideoInfoQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.entity.vo.UserInfoVO;
import com.easylive.service.UserFocusService;
import com.easylive.service.UserInfoService;
import com.easylive.service.VideoInfoService;
import com.easylive.utils.CopyTools;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.*;

@RestController
@RequestMapping("/uhome")
@Validated
public class UHomeController extends ABaseController{


    @Resource
    private UserInfoService userInfoService;

    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private UserFocusService userfocusService;



    @RequestMapping("getUserInfo")
    public ResponseVO getUserInfo(@NotEmpty String userId){
        ToKenUserInfoDto toKenUserInfoDto =getToKenUserInfoDto();
        userId = userId.replace("}", "");
        UserInfo userInfo = userInfoService.getUserDetailInfo(toKenUserInfoDto==null?null: toKenUserInfoDto.getUserId(),userId);
        UserInfoVO userInfoVO = CopyTools.copy(userInfo, UserInfoVO.class);
        return getSuccessResponseVO(userInfoVO);
    }

    @RequestMapping("updateUserInfo")
    public ResponseVO updateUserInfo(
                                     @NotEmpty @Size(max=20) String nickName,
                                     @NotEmpty @Size(max=100) String avatar,
                                     @NotNull Integer sex,
                                     @Size(max=10) String birthday,
                                     @Size(max=150) String school,
                                     @Size(max=80) String personIntroduction,
                                     @Size(max=300)String noticeInfo
                                     ) {
      ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
      UserInfo userInfo = new UserInfo();
      userInfo.setUserId(toKenUserInfoDto.getUserId());
      userInfo.setNickName(nickName);
      userInfo.setAvatar(avatar);
      userInfo.setSex(sex);
      userInfo.setBirthday(birthday);
      userInfo.setSchool(school);
      userInfo.setPersonIntroduction(personIntroduction);
      userInfo.setNoticeInfo(noticeInfo);
      userInfoService.updateUserInfo(userInfo,toKenUserInfoDto);
      return getSuccessResponseVO(null);
    }

    @RequestMapping("/saveTheme")
    public ResponseVO saveTheme(@Max (10) @Min (1)@NotNull Integer theme){
    	ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        UserInfo userInfo = new UserInfo();
        userInfo.setTheme(theme);
        userInfoService.updateUserInfoByUserId(userInfo,toKenUserInfoDto.getUserId());
    	return getSuccessResponseVO(null);
    }

    @RequestMapping("/focus")
    public ResponseVO focus(@NotEmpty String focusUserId){
    	ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
    	userfocusService.focusUser(toKenUserInfoDto.getUserId(),focusUserId);
    	return getSuccessResponseVO(null);
    }

    @RequestMapping("/cancelFocus")
    public ResponseVO cancelFocus(@NotEmpty String focusUserId){
    	ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
    	userfocusService.cancelFocus(toKenUserInfoDto.getUserId(),focusUserId);
    	return getSuccessResponseVO(null);
    }


    @RequestMapping("/loadFocusList")
    public ResponseVO loadFocusList(Integer pageNo){

        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        UserFocusQuery focusQuery = new UserFocusQuery();
        focusQuery.setUserId(toKenUserInfoDto.getUserId());
        focusQuery.setPageNo(pageNo);
        focusQuery.setOrderBy("focus_time desc");
        focusQuery.setQueryType(Constants.ZERO);
        PaginationResultVO resultVO = userfocusService.findListByPage(focusQuery);
        return getSuccessResponseVO(resultVO);
    }
    @RequestMapping("/loadFansList")
    public ResponseVO loadFansList(Integer pageNo){

        ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
        UserFocusQuery focusQuery = new UserFocusQuery();
        focusQuery.setFocusUserId(toKenUserInfoDto.getUserId());
        focusQuery.setPageNo(pageNo);
        focusQuery.setOrderBy("focus_time desc");
        focusQuery.setQueryType(Constants.ONE);
        PaginationResultVO resultVO = userfocusService.findListByPage(focusQuery);
        return getSuccessResponseVO(resultVO);
    }

    //主页视频
    @RequestMapping("/loadVideoList")
    public ResponseVO loadVideoList(@NotEmpty String userId, Integer type,Integer pageNo,String videoName,Integer orderType){
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        if(type!=null)
        {
            videoInfoQuery.setPageSize(PageSize.SIZE10.getSize());
        }
        VideoOrderTypeEnum videoOrderTypeEnum = VideoOrderTypeEnum.getByType(orderType);
        if(videoOrderTypeEnum==null)
        {
            videoOrderTypeEnum = VideoOrderTypeEnum.CREATE_TIME;
        }
        videoInfoQuery.setOrderBy(videoOrderTypeEnum.getField()+" desc");
        videoInfoQuery.setVideoNameFuzzy(videoName);
        videoInfoQuery.setUserId(userId);
        videoInfoQuery.setPageNo(pageNo);
        PaginationResultVO resultVO = videoInfoService.findListByPage(videoInfoQuery);
        return getSuccessResponseVO(resultVO);
    }
}
