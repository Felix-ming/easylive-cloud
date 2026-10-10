package com.easylive.service.impl;

import com.easylive.api.consumer.InteractClient;
import com.easylive.component.EsSearchCompoent;
import com.easylive.component.RedisComponent;
import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.SysSettingDto;
import com.easylive.entity.enums.*;
import com.easylive.mappers.VideoInfoFileMapper;
import com.easylive.mappers.VideoInfoFilePostMapper;
import com.easylive.mappers.VideoInfoMapper;
import com.easylive.entity.po.*;
import com.easylive.entity.query.*;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.exception.BusinessException;
import com.easylive.mappers.UserInfoMapper;
import com.easylive.mappers.VideoInfoPostMapper;
import com.easylive.service.VideoInfoService;
import com.easylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/**
 * 视频信息 业务接口实现
 */
@Service("videoInfoService")
@Slf4j
public class VideoInfoServiceImpl implements VideoInfoService {

	@Resource
	private VideoInfoMapper<VideoInfo, VideoInfoQuery> videoInfoMapper;
    @Resource
    private VideoInfoPostMapper<VideoInfoPost, VideoInfoPostQuery> videoInfoPostMapper;
    @Resource
    private RedisComponent redisComponent;
    @Resource
    private UserInfoServiceImpl userInfoService;

	private static ExecutorService executorService = Executors.newFixedThreadPool(10);
    @Resource
    private VideoInfoFileMapper<VideoInfoFile, VideoInfoFileQuery> videoInfoFileMapper;
    @Resource
    private VideoInfoFilePostMapper<VideoInfoFilePost, VideoInfoFilePostQuery> videoInfoFilePostMapper;


	@Resource
	private InteractClient interactClient;
//	@Resource
//	private VideoDanmuMapper<VideoDanmu, VideoDanmuQuery> videoDanmuMapper;
//
//	@Resource
//	private VideoCommentMapper<VideoComment, VideoCommentQuery> videoCommentMapper;

	@Resource
	AppConfig appConfig;
	@Resource
	EsSearchCompoent esSearchCompoent;
    @Resource
    private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;


	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoInfo> findListByParam(VideoInfoQuery param) {
		return this.videoInfoMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoInfoQuery param) {
		return this.videoInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoInfo> findListByPage(VideoInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoInfo> list = this.findListByParam(param);
		PaginationResultVO<VideoInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoInfo bean) {
		return this.videoInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoInfo bean, VideoInfoQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoInfoQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据VideoId获取对象
	 */
	@Override
	public VideoInfo getVideoInfoByVideoId(String videoId) {
		return this.videoInfoMapper.selectByVideoId(videoId);
	}

	/**
	 * 根据VideoId修改
	 */
	@Override
	public Integer updateVideoInfoByVideoId(VideoInfo bean, String videoId) {
		return this.videoInfoMapper.updateByVideoId(bean, videoId);
	}

	/**
	 * 根据VideoId删除
	 */
	@Override
	public Integer deleteVideoInfoByVideoId(String videoId) {
		return this.videoInfoMapper.deleteByVideoId(videoId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void changeInteration(String userId,String videoId, String interaction) {
		VideoInfo videoInfo = new VideoInfo();
		videoInfo.setInteraction(interaction);
		VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
		videoInfoQuery.setUserId(userId);
		videoInfoQuery.setVideoId(videoId);
		this.videoInfoMapper.updateByParam(videoInfo, videoInfoQuery);
		VideoInfoPost videoInfoPost = new VideoInfoPost();
		videoInfoPost.setInteraction(interaction);
		VideoInfoPostQuery videoInfoPostQuery = new VideoInfoPostQuery();
		videoInfoPostQuery.setVideoId(videoId);
		videoInfoPostQuery.setUserId(userId);
		this.videoInfoPostMapper.updateByParam(videoInfoPost, videoInfoPostQuery);
	}

	@Override
	public void deleteVideo(String videoId, String userId){
		VideoInfoPost videoInfoPost = this.videoInfoPostMapper.selectByVideoId(videoId);
		if(videoInfoPost==null||userId!=null&&!userId.equals(videoInfoPost.getUserId()))
		{
			throw new BusinessException(ResponseCodeEnum.CODE_404);
		}
		this.videoInfoMapper.deleteByVideoId(videoId);
		this.videoInfoPostMapper.deleteByVideoId(videoId);

		SysSettingDto sysSettingDto = redisComponent.getSySettingDto();
		//TODO 减去用户的硬币
		userInfoMapper.updateCoinCountInfo(videoInfoPost.getUserId(),-sysSettingDto.getPostVideoCoinCount());
		//TODO 删除es信息
		esSearchCompoent.delDoc(videoId);

        // 异步线程删除
		executorService.execute(()-> {
			//TODO 删除优化
			VideoInfoFileQuery videoInfoFileQuery = new VideoInfoFileQuery();
			videoInfoFileQuery.setVideoId(videoId);

			//删除分p
			videoInfoFileMapper.deleteByParam(videoInfoFileQuery);

			VideoInfoFilePostQuery videoInfoFilePostQuery = new VideoInfoFilePostQuery();
			videoInfoFilePostQuery.setVideoId(videoId);
			videoInfoFilePostMapper.deleteByParam(videoInfoFilePostQuery);

//			//删除弹幕
//			VideoDanmuQuery videoDanmuQuery = new VideoDanmuQuery();
//			videoDanmuQuery.setVideoId(videoId);
//			videoDanmuMapper.deleteByParam(videoDanmuQuery);
//
//			//删除评论
//			VideoCommentQuery videoCommentQuery = new VideoCommentQuery();
//			videoCommentQuery.setVideoId(videoId);
//			videoCommentMapper.deleteByParam(videoCommentQuery);

			//TODO 调用互动模块 删除弹幕 删除评论
			interactClient.delCommentByVideoId(videoId);
			interactClient.delDanmuByVideoId(videoId);


			List<VideoInfoFile> videoInfoFileList = videoInfoFileMapper.selectList(videoInfoFileQuery);
			for(VideoInfoFile item : videoInfoFileList)
			{
				try{
					FileUtils.deleteDirectory(new File( appConfig.getProjectFolder()+Constants.FILE_FOLDER+item.getFilePath()));
				}catch (IOException e)
				{
					log.error("删除文件失败",e);
				}
			}
		});
	}

	@Override
	public void addReadCount(String videoId) {
		this.videoInfoMapper.updateCountInfo(videoId, UserActionTypeEnum.VIDEO_PLAY.getField(), 1);
	}

	@Override
	public void recommendVideo(String videoId) {
		VideoInfo videoInfo = videoInfoMapper.selectByVideoId(videoId);
		if(videoInfo==null)
		{
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		Integer recommendType = null;
		if(VideoRecommendTypeEnum.RECOMMEND.getType().equals(videoInfo.getRecommendType()))
		{
			recommendType = VideoRecommendTypeEnum.NO_RECOMMEND.getType();
		}else{
			recommendType = VideoRecommendTypeEnum.RECOMMEND.getType();
		}
		VideoInfo updateInfo = new VideoInfo();
		updateInfo.setRecommendType(recommendType);
		videoInfoMapper.updateByVideoId(updateInfo, videoId);
	}

	@Override
	public void updateCountInfo(String videoId, String fileId, Integer changeCount) {
		videoInfoMapper.updateCountInfo(videoId, fileId, changeCount);
	}

	@Override
	public void updateDocCount(String videoId, SearchOrderTypeEnum searchOrderTypeEnum, Integer changeCount) {
		esSearchCompoent.updateDocCount(videoId, searchOrderTypeEnum.getField(), changeCount);
	}
}