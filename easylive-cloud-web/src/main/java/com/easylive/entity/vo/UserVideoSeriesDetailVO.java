package com.easylive.entity.vo;

import com.easylive.entity.po.UserVideoSeries;
import com.easylive.entity.po.UserVideoSeriesVideo;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;


@Data
@AllArgsConstructor
public class UserVideoSeriesDetailVO {

    private UserVideoSeries videoSeries;
    private List<UserVideoSeriesVideo> seriesVideoList;
}
