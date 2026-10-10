package com.easylive.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class SysSettingDto {
    private static final long serialVersionUID = -90520876542443938L;
    private Integer registerCoinCount = 10;
    private Integer postVideoCoinCount = 5;
    private Integer videoSize=10;
    private Integer videoPCount=10;
    private Integer videoCount = 10;
    private Integer commentCount =10;
    private Integer danmuCount=20;
}
