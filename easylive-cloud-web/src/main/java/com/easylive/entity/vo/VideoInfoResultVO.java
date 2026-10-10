package com.easylive.entity.vo;

import com.easylive.entity.po.VideoInfo;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class VideoInfoResultVO {
    private VideoInfo videoInfo;
    private List userActionList;
}
