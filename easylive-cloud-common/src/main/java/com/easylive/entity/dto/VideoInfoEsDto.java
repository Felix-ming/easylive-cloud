package com.easylive.entity.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * 视频信息
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VideoInfoEsDto implements Serializable {


	/**
	 * 视频ID
	 */
	private String videoId;

	/**
	 * 视频封面
	 */
	private String videoCover;

	/**
	 * 视频名称
	 */
	private String videoName;

	/**
	 * 用户ID
	 */
	private String userId;

	/**
	 * 创建时间
	 */
	@JSONField(format="yyyy-MM-dd HH:mm:ss")
	private Date createTime;


	/**
	 * 标签
	 */
	private String tags;


	/**
	 * 播放数量
	 */
	private Integer playCount;


	/**
	 * 弹幕数量
	 */
	private Integer danmuCount;

	/**
	 * 收藏数量
	 */
	private Integer collectCount;

}
