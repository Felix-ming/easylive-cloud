package com.easylive.controller;


import com.easylive.annotation.Globallntercepter;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.po.StatisticsInfo;
import com.easylive.entity.query.StatisticsInfoQuery;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.StatisticsInfoService;
import com.easylive.utils.DateUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/ucenter")
@Validated
public class UcenterStatistcsController extends ABaseController{
    @Resource
    private StatisticsInfoService statisticsInfoService;

    @RequestMapping("/getActualTimeStatisticsInfo")
    @Globallntercepter(checkLogin = true)
    public ResponseVO getActualTimeStatisticsInfo(){
        ToKenUserInfoDto toKenUserInfoDto=getToKenUserInfoDto();
        String preDate = DateUtil.getBeforeDayDate(1);
        StatisticsInfoQuery param = new StatisticsInfoQuery();
        param.setStatisticsDate(preDate);
        param.setUserId(toKenUserInfoDto.getUserId());
        List<StatisticsInfo> preDayData = statisticsInfoService.findListByParam(param);
        Map<Integer,Integer> preDayDataMap = preDayData.stream().collect(Collectors.toMap(StatisticsInfo::getDataType,StatisticsInfo::getStatisticsCount,(item1, item2)->item2));
        Map<String,Integer> totalCountInfo = statisticsInfoService.getStatisticInfoActualTime(toKenUserInfoDto.getUserId());
        Map<String,Object> result = new HashMap<>();
        result.put("preDayData",preDayDataMap);
        result.put("totalCountInfo",totalCountInfo);
        return getSuccessResponseVO(result);
    }

    @RequestMapping("/getWeekStatisticsInfo")
    @Globallntercepter(checkLogin = true)
    public ResponseVO getWeekStatisticsInfo(Integer dataType){
        ToKenUserInfoDto toKenUserInfoDto=getToKenUserInfoDto();

        List<String> dateList = DateUtil.getBeforeDates(7);
        StatisticsInfoQuery param = new StatisticsInfoQuery();
        param.setDataType(dataType);
        param.setUserId(toKenUserInfoDto.getUserId());
        param.setStatisticsDateStart(dateList.get(0));
        param.setStatisticsDateEnd(dateList.get(dateList.size()-1));
        param.setOrderBy("statistics_date asc");
        List<StatisticsInfo> statisticsInfoList = statisticsInfoService.findListByParam(param);
        Map<String,StatisticsInfo> dataMap = statisticsInfoList.stream().collect(Collectors.toMap(item->item.getStatisticsDate(), Function.identity(),(data1,data2)->data2));
        List<StatisticsInfo> resultDataList = new ArrayList<>();
        for(String date:dateList)
        {
            StatisticsInfo dataItem = dataMap.get(date);
            if(dataItem==null)
            {
                dataItem = new StatisticsInfo();
                dataItem.setStatisticsDate(date);
                dataItem.setStatisticsCount(0);
            }
            resultDataList.add(dataItem);
        }
        return getSuccessResponseVO(resultDataList);
    }
}
