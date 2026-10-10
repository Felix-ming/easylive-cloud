package com.easylive.entity.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CountInfoDto {
    private Integer playCount;
    private Integer likeCount;

}
