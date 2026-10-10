package com.easylive.service.impl;

import com.easylive.entity.enums.PageSize;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.entity.po.UserVideoSeries;
import com.easylive.entity.po.UserVideoSeriesVideo;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.query.SimplePage;
import com.easylive.entity.query.UserVideoSeriesQuery;
import com.easylive.entity.query.UserVideoSeriesVideoQuery;
import com.easylive.entity.query.VideoInfoQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.exception.BusinessException;
import com.easylive.mappers.UserVideoSeriesMapper;
import com.easylive.mappers.UserVideoSeriesVideoMapper;
import com.easylive.mappers.VideoInfoMapper;
import com.easylive.service.UserVideoSeriesService;
import com.easylive.utils.StringTools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * 用户视频序列归档 业务接口实现
 */
@Service("userVideoSeriesService")
public class UserVideoSeriesServiceImpl implements UserVideoSeriesService {

	@Resource
	private UserVideoSeriesMapper<UserVideoSeries, UserVideoSeriesQuery> userVideoSeriesMapper;
    @Resource
    private VideoInfoMapper<VideoInfo, VideoInfoQuery> videoInfoMapper;

	@Resource
	private UserVideoSeriesVideoMapper<UserVideoSeriesVideo, UserVideoSeriesVideoQuery> userVideoSeriesVideoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<UserVideoSeries> findListByParam(UserVideoSeriesQuery param) {
		return this.userVideoSeriesMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(UserVideoSeriesQuery param) {
		return this.userVideoSeriesMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<UserVideoSeries> findListByPage(UserVideoSeriesQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<UserVideoSeries> list = this.findListByParam(param);
		PaginationResultVO<UserVideoSeries> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(UserVideoSeries bean) {
		return this.userVideoSeriesMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<UserVideoSeries> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userVideoSeriesMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<UserVideoSeries> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userVideoSeriesMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(UserVideoSeries bean, UserVideoSeriesQuery param) {
		StringTools.checkParam(param);
		return this.userVideoSeriesMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(UserVideoSeriesQuery param) {
		StringTools.checkParam(param);
		return this.userVideoSeriesMapper.deleteByParam(param);
	}

	/**
	 * 根据SeriesId获取对象
	 */
	@Override
	public UserVideoSeries getUserVideoSeriesBySeriesId(Integer seriesId) {
		return this.userVideoSeriesMapper.selectBySeriesId(seriesId);
	}

	/**
	 * 根据SeriesId修改
	 */
	@Override
	public Integer updateUserVideoSeriesBySeriesId(UserVideoSeries bean, Integer seriesId) {
		return this.userVideoSeriesMapper.updateBySeriesId(bean, seriesId);
	}

	/**
	 * 根据SeriesId删除
	 */
	@Override
	public Integer deleteUserVideoSeriesBySeriesId(Integer seriesId) {
		return this.userVideoSeriesMapper.deleteBySeriesId(seriesId);
	}

	@Override
	public List<UserVideoSeries> getUserAllSeries(String userId) {
		return userVideoSeriesMapper.selectUserAllSeries(userId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void saveUserVideoSeries(UserVideoSeries bean, String videoIds) {
		if(bean.getSeriesId()==null&&StringTools.isEmpty(videoIds))
		{
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		if(bean.getSeriesId()==null)
		{
			checkVideoIds(bean.getUserId(), videoIds);
			bean.setUpdateTime(new Date());
			bean.setSort(this.userVideoSeriesMapper.selectMaxSort(bean.getUserId())+1);
			//insert和add的区别
			this.userVideoSeriesMapper.insert(bean);
			this.saveSeriesVideo(bean.getUserId(), bean.getSeriesId(), videoIds);

		}else {
			UserVideoSeriesQuery query = new UserVideoSeriesQuery();
			query.setSeriesId(bean.getSeriesId());
			query.setUserId(bean.getUserId());
			this.userVideoSeriesMapper.updateByParam(bean, query);
		}

	}
	public void checkVideoIds(String userId,String videoIds)
	{
		String[] videoIdArray = videoIds.split(",");
		VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
		videoInfoQuery.setVideoIdArray(videoIdArray);
		videoInfoQuery.setUserId(userId);
		Integer count = videoInfoMapper.selectCount(videoInfoQuery);
		if(videoIdArray.length!=count)
		{
			throw new BusinessException(ResponseCodeEnum.CODE_601);
		}
	}


	//添加视频
	@Override
	public void saveSeriesVideo(String userId, Integer seriesId, String videoIds) {
		UserVideoSeries userVideoSeries = userVideoSeriesMapper.selectBySeriesId(seriesId);
		if(userVideoSeries==null||!userVideoSeries.getUserId().equals(userId))
		{
			throw new BusinessException(ResponseCodeEnum.CODE_601);
		}
		this.checkVideoIds(userId, videoIds);
		String[] videoIdArray = videoIds.split(",");
		Integer sort = this.userVideoSeriesVideoMapper.selectMaxSort(seriesId);
		List<UserVideoSeriesVideo> seriesVideoList = new ArrayList<>();
		for(String videoId:videoIdArray)
		{
			UserVideoSeriesVideo seriesVideo = new UserVideoSeriesVideo();
			seriesVideo.setSeriesId(seriesId);
			seriesVideo.setVideoId(videoId);
			seriesVideo.setSort(++sort);
			seriesVideo.setUserId(userId);
			seriesVideoList.add(seriesVideo);
		}
		this.userVideoSeriesVideoMapper.insertBatch(seriesVideoList);
	}

	@Override
	public void delSeriesVideo(String userId, Integer seriesId, String videoId) {
		UserVideoSeriesVideoQuery query = new UserVideoSeriesVideoQuery();
		query.setSeriesId(seriesId);
		query.setVideoId(videoId);
		query.setUserId(userId);
		this.userVideoSeriesVideoMapper.deleteByParam(query);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delVideoSeries(String userId, Integer seriesId) {
		UserVideoSeriesQuery seriesQuery = new UserVideoSeriesQuery();
		seriesQuery.setSeriesId(seriesId);
		seriesQuery.setUserId(userId);
		Integer count = this.userVideoSeriesMapper.deleteByParam(seriesQuery);
		if(count==0)
		{
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		UserVideoSeriesVideoQuery videoQuery = new UserVideoSeriesVideoQuery();
		videoQuery.setSeriesId(seriesId);
		videoQuery.setUserId(userId);
		this.userVideoSeriesVideoMapper.deleteByParam(videoQuery);
	}

	@Override
	public void changeVideoSeriesSort(String userId, String seriesIds) {
		String[] seriesIdArray = seriesIds.split(",");
		List<UserVideoSeries> videoSeriesList=new ArrayList<>();
		Integer sort=0;
		for(String seriesId:seriesIdArray){
			UserVideoSeries series = new UserVideoSeries();
			series.setSeriesId(Integer.parseInt(seriesId));
			series.setUserId(userId);
			series.setSort(++sort);
			videoSeriesList.add(series);
		}
		userVideoSeriesMapper.changeSort(videoSeriesList);
	}

	@Override
	public List<UserVideoSeries> findListWithVideoList(UserVideoSeriesQuery seriesQuery) {
		return userVideoSeriesMapper.selectListWithVideoList(seriesQuery);
	}
}