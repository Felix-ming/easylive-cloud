package com.easylive.service.impl;

import com.easylive.component.EsSearchCompoent;
import com.easylive.component.RedisComponent;
import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.SysSettingDto;
import com.easylive.entity.dto.UploadingFileDto;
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
import com.easylive.service.VideoInfoPostService;
import com.easylive.utils.CopyTools;
import com.easylive.utils.FFmpegUtils;
import com.easylive.utils.StringTools;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 视频信息 业务接口实现
 */
@Slf4j
@Service("videoInfoPostService")
@Transactional(rollbackFor = Exception.class)
public class VideoInfoPostServiceImpl implements VideoInfoPostService {

	@Resource
	private VideoInfoPostMapper<VideoInfoPost, VideoInfoPostQuery> videoInfoPostMapper;



	@Resource
	private VideoInfoMapper<VideoInfo, VideoInfoQuery> videoInfoMapper;

	@Resource
	private VideoInfoFileMapper<VideoInfoFile,VideoInfoFileQuery> videoInfoFileMapper;
    @Autowired
    private RedisComponent redisComponent;
	@Resource
	private AppConfig appConfig;
	@Resource
	private FFmpegUtils ffmpegUtils;

	@Resource
	private EsSearchCompoent esSearchCompoent;

	@Resource
	private VideoInfoFilePostMapper<VideoInfoFilePost, VideoInfoFilePostQuery> videoInfoFilePostMapper;
    @Resource
    private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoInfoPost> findListByParam(VideoInfoPostQuery param) {
		return this.videoInfoPostMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoInfoPostQuery param) {
		return this.videoInfoPostMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoInfoPost> findListByPage(VideoInfoPostQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoInfoPost> list = this.findListByParam(param);
		PaginationResultVO<VideoInfoPost> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoInfoPost bean) {
		return this.videoInfoPostMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoInfoPost> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoPostMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoInfoPost> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoPostMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoInfoPost bean, VideoInfoPostQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoPostMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoInfoPostQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoPostMapper.deleteByParam(param);
	}

	/**
	 * 根据VideoId获取对象
	 */
	@Override
	public VideoInfoPost getVideoInfoPostByVideoId(String videoId) {
		return this.videoInfoPostMapper.selectByVideoId(videoId);
	}

	/**
	 * 根据VideoId修改
	 */
	@Override
	public Integer updateVideoInfoPostByVideoId(VideoInfoPost bean, String videoId) {
		return this.videoInfoPostMapper.updateByVideoId(bean, videoId);
	}

	/**
	 * 根据VideoId删除
	 */
	@Override
	public Integer deleteVideoInfoPostByVideoId(String videoId) {
		return this.videoInfoPostMapper.deleteByVideoId(videoId);
	}

	@Override
	public void saveVideoInfo(VideoInfoPost videoInfoPost, List<VideoInfoFilePost> uploadFileList) {
		if(uploadFileList.size()>redisComponent.getSySettingDto().getVideoCount()) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		if(!StringTools.isEmpty(videoInfoPost.getVideoId())) {
			//不为空则是更新
			VideoInfoPost videoInfoPostDb = this.videoInfoPostMapper.selectByVideoId(videoInfoPost.getVideoId());
			if(videoInfoPostDb==null) {
				throw new BusinessException(ResponseCodeEnum.CODE_600);
			}
			if(ArrayUtils.contains(new Integer[]{VideoStatusEnum.STATUS0.getStatus(),VideoStatusEnum.STATUS2.getStatus()},videoInfoPostDb.getStatus())){
				throw new BusinessException(ResponseCodeEnum.CODE_600);
			}
		}
		Date curDate = new Date();
		String videoId = videoInfoPost.getVideoId();
		List<VideoInfoFilePost> deleteFileList = new ArrayList<>();
		List<VideoInfoFilePost> addFileList = uploadFileList;
		if(StringTools.isEmpty(videoId)) {
			//没有视频id
			videoId = StringTools.getRandomString(Constants.LENGTH_10);
			videoInfoPost.setVideoId(videoId);
			videoInfoPost.setCreateTime(curDate);
			videoInfoPost.setLastUpdateTime(curDate);
			videoInfoPost.setStatus(VideoStatusEnum.STATUS0.getStatus());
			this.videoInfoPostMapper.insert(videoInfoPost);
		}else{
			//有视频id
			//更改
			VideoInfoFilePostQuery fileQuery = new VideoInfoFilePostQuery();
			fileQuery.setVideoId(videoId);
			fileQuery.setUserId(videoInfoPost.getUserId());
			List<VideoInfoFilePost> dbInfoFileList=this.videoInfoFilePostMapper.selectList(fileQuery);
			Map<String,VideoInfoFilePost> uploadFileMap=uploadFileList.stream().collect(Collectors.toMap(item->item.getUploadId(),Function.identity(),
					(data1,data2)->data2));
			Boolean updateFileName = false;
			for(VideoInfoFilePost fileInfo:dbInfoFileList) {
				VideoInfoFilePost uploadFile=uploadFileMap.get(fileInfo.getUploadId());
				//在传过来的数据当中找不到
				if(uploadFile==null) {
					//找出删除了的文件
					deleteFileList.add(fileInfo);
				}else if(!uploadFile.getFileName().equals(fileInfo.getFileName())) {
					//修改文件名
					updateFileName = true;
				}
			}

			addFileList = uploadFileList.stream().filter(item->item.getFileId()==null).collect(Collectors.toList());
			videoInfoPost.setLastUpdateTime(curDate);
			Boolean changeVideoInfo = this.changeVideoInfo(videoInfoPost);
			if(addFileList!=null && !addFileList.isEmpty()) {
				videoInfoPost.setStatus(VideoStatusEnum.STATUS0.getStatus());
				//新增了文件
			}else if(changeVideoInfo||updateFileName) {
				//没有新增文件，但是改内容了
				videoInfoPost.setStatus(VideoStatusEnum.STATUS2.getStatus());
			}
			this.videoInfoPostMapper.updateByVideoId(videoInfoPost,videoInfoPost.getVideoId());
		}


		//处理删除后或者新增后的逻辑
		if(!deleteFileList.isEmpty()) {
			//删除并且放入消息队列
			List<String> delFileList = deleteFileList.stream().map(item->item.getFileId()).collect(Collectors.toList());
			this.videoInfoFilePostMapper.deleteBatchByFileId(delFileList,videoInfoPost.getVideoId());
			List<String> delFilePathList = deleteFileList.stream().map(item->item.getFilePath()).collect(Collectors.toList());
			redisComponent.addFile2DelQueue(videoId,delFilePathList);
		}
		//有更新转码中
		Integer index =1;
		for(VideoInfoFilePost videoInfoFile:uploadFileList) {
			videoInfoFile.setFileIndex(index++);
			videoInfoFile.setVideoId(videoId);
			videoInfoFile.setUserId(videoInfoPost.getUserId());
			if(videoInfoFile.getFileId()==null){
				videoInfoFile.setFileId(StringTools.getRandomString(Constants.LENGTH_20));
				videoInfoFile.setUpdateType(VideoFileUpdateTypeEnum.UPDATE.getStatus());
				videoInfoFile.setTransferResult(VideoFileTransferResultEnum.TRANSFER.getStatus());
			}
		}
		this.videoInfoFilePostMapper.insertOrUpdateBatch(uploadFileList);
		//TODO
		if(addFileList!=null && !addFileList.isEmpty()) {
			for(VideoInfoFilePost videoInfoFile:addFileList) {
				videoInfoFile.setVideoId(videoId);
				videoInfoFile.setUserId(videoInfoPost.getUserId());
			}
			redisComponent.addFile2TransforQueue(addFileList);
		}
	}
	private Boolean changeVideoInfo(VideoInfoPost videoInfoPost) {
		VideoInfoPost dbInfo = this.videoInfoPostMapper.selectByVideoId(videoInfoPost.getVideoId());
		// 标题，封面，标签，简介
		if (!videoInfoPost.getVideoName().equals(dbInfo.getVideoName())
				|| !videoInfoPost.getVideoCover().equals(dbInfo.getVideoCover())
				|| !videoInfoPost.getTags().equals(dbInfo.getTags())
				|| !videoInfoPost.getIntroduction().equals(dbInfo.getIntroduction()==null?"":dbInfo.getIntroduction())) {
			return true;
		} else {
			return false;
		}
	}
	//转码逻辑
	@Override
	public void transferVideoFile(VideoInfoFilePost videoInfoFilePost) {
		VideoInfoFilePost updateFilePost = new VideoInfoFilePost();
		try {
			UploadingFileDto fileDto = redisComponent.getUploadVideoFile(videoInfoFilePost.getUserId(), videoInfoFilePost.getUploadId());
			String tempFilePath = appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_FOLDER_TEMP + fileDto.getFilePath();
			File tempFile = new File(tempFilePath);
			String targetFilePath = appConfig.getProjectFolder() + Constants.FILE_FOLDER+Constants.FILE_VIDEO + fileDto.getFilePath();
			File targetFile = new File(targetFilePath);
			FileUtils.copyDirectory(tempFile, targetFile);
			//删除临时目录
			FileUtils.forceDelete(tempFile);
			redisComponent.delVideoFileInfo(videoInfoFilePost.getUserId(), videoInfoFilePost.getUploadId());

			//合并并且删除多余文件
			String completeVideo = targetFilePath + Constants.TEMP_VIDEO_NAME;
			this.union(targetFilePath,completeVideo,true);

			//获取播放时长
			Integer duration = ffmpegUtils.getVideoInfoDuration(completeVideo);
			updateFilePost.setDuration(duration);
			updateFilePost.setFileSize(new File(completeVideo).length());
			updateFilePost.setFilePath(Constants.FILE_VIDEO+fileDto.getFilePath());
			updateFilePost.setTransferResult(VideoFileTransferResultEnum.SUCCESS.getStatus());
			this.converVideo2Ts(completeVideo);
		} catch (Exception e) {
			log.error("文件转码失败", e);
			updateFilePost.setTransferResult(VideoFileTransferResultEnum.FAIL.getStatus());
		}finally{
			videoInfoFilePostMapper.updateByUploadIdAndUserId(updateFilePost,videoInfoFilePost.getUploadId(),videoInfoFilePost.getUserId());
			VideoInfoFilePostQuery filePostQuery = new VideoInfoFilePostQuery();
			filePostQuery.setVideoId(videoInfoFilePost.getVideoId());
			filePostQuery.setTransferResult(VideoFileTransferResultEnum.FAIL.getStatus());
			Integer failCount = videoInfoFilePostMapper.selectCount(filePostQuery);
			if(failCount>0){
				VideoInfoPost vidoInfoPost = new VideoInfoPost();
				vidoInfoPost.setStatus(VideoStatusEnum.STATUS1.getStatus());
				videoInfoPostMapper.updateByVideoId(vidoInfoPost,videoInfoFilePost.getVideoId());
				return;
			}
			filePostQuery.setTransferResult(VideoFileTransferResultEnum.TRANSFER.getStatus());
			Integer transferCount = videoInfoFilePostMapper.selectCount(filePostQuery);
			if(transferCount==0){
				Integer duration = videoInfoFilePostMapper.sumDuration(videoInfoFilePost.getVideoId());
				VideoInfoPost videoUpdate = new VideoInfoPost();
				videoUpdate.setStatus(VideoStatusEnum.STATUS2.getStatus());
				videoUpdate.setDuration(duration);
				videoInfoPostMapper.updateByVideoId(videoUpdate,videoInfoFilePost.getVideoId());
			}

		}
	}
	private void converVideo2Ts(String completeVideo) {
		File videoFile = new File(completeVideo);
		//拿到父目录
		File tsFolder = videoFile.getParentFile();
		String codec = ffmpegUtils.getVideoCodec(completeVideo);
		if(codec==Constants.VIDEO_CODE_HEVC){
			String newFileName = completeVideo+Constants.VIDEO_CODE_TEMP_FILE_SUFFIX;
			new File(completeVideo).renameTo(new File(newFileName));
			ffmpegUtils.convertHevc2Mp4(newFileName,completeVideo);
			new File(newFileName).delete();
		}
		ffmpegUtils.convertVideo2Ts(tsFolder,completeVideo);
		videoFile.delete();
	}
    //TODO
	private void union(String dirPath, String toFilePath, Boolean delSource) {
		File dir = new File(dirPath);
		if (!dir.exists()) {
			throw new BusinessException("目录不存在");
		}
		File fileList[] = dir.listFiles();
		File targetFile = new File(toFilePath);
		try (RandomAccessFile writeFile = new RandomAccessFile(targetFile, "rw")) {
			byte[] b = new byte[1024 * 10];
			for (int i = 0; i < fileList.length; i++) {
				int len = -1;
				// 创建读取文件的对象
				File chunkFile = new File(dirPath + File.separator + i);
				RandomAccessFile readFile = null;
				try {
					readFile = new RandomAccessFile(chunkFile,"r");
					while ((len = readFile.read(b)) != -1) {
						writeFile.write(b, 0, len);
					}
				} catch (Exception e) {
					log.error("合并分片失败", e);
					throw new BusinessException("合并文件失败");
				} finally {
					readFile.close();
				}
			}
		} catch (Exception e) {
			throw new BusinessException("合并文件" + dirPath + "出错了");
		} finally {
			if (delSource) {
				for (int i = 0; i < fileList.length; i++) {
					fileList[i].delete();
				}
			}
		}
	}
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void auditVideo(String videoId,Integer status,String reason) throws IOException {
		VideoStatusEnum videoStatusEnum = VideoStatusEnum.getByStatus(status);
		if (videoStatusEnum == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}

		VideoInfoPost videoInfoPost = new VideoInfoPost();
		videoInfoPost.setStatus(status);
		VideoInfoPostQuery videoInfoPostQuery = new VideoInfoPostQuery();
		videoInfoPostQuery.setStatus(VideoStatusEnum.STATUS2.getStatus());
		videoInfoPostQuery.setVideoId(videoId);
		Integer auditCount = this.videoInfoPostMapper.updateByParam(videoInfoPost, videoInfoPostQuery);

		//代表没有这个视频
		if (auditCount == 0) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		VideoInfoFilePost videoInfoFilePost = new VideoInfoFilePost();
		videoInfoFilePost.setUpdateType(VideoFileUpdateTypeEnum.NO_UPDATE.getStatus());

		VideoInfoFilePostQuery filePostQuery = new VideoInfoFilePostQuery();
		filePostQuery.setVideoId(videoId);
		this.videoInfoFilePostMapper.updateByParam(videoInfoFilePost, filePostQuery);

		//审核不通过直接返回
		if (VideoStatusEnum.STATUS4 == videoStatusEnum) {
			return;
		}
		VideoInfoPost infoPost = this.videoInfoPostMapper.selectByVideoId(videoId);
		VideoInfo dbVideoInfo = this.videoInfoMapper.selectByVideoId(videoId);
		if(dbVideoInfo==null) {
			SysSettingDto sysSettingDto = redisComponent.getSySettingDto();
			//TODO 给用户添加硬币
			userInfoMapper.updateCoinCountInfo(infoPost.getUserId(),sysSettingDto.getPostVideoCoinCount());
		}
		//更新发布消息到正式表
		VideoInfo videoInfo = CopyTools.copy(infoPost,VideoInfo.class);
		this.videoInfoMapper.insertOrUpdate(videoInfo);
		//更新视频信息到正式表 先删除后添加
		VideoInfoFileQuery videoInfoFileQuery = new VideoInfoFileQuery();
		videoInfoFileQuery.setVideoId(videoId);
		this.videoInfoFileMapper.deleteByParam(videoInfoFileQuery);

		//TODO

		VideoInfoFilePostQuery videoInfoFilePostQuery = new VideoInfoFilePostQuery();
		videoInfoFilePostQuery.setVideoId(videoId);

		List<VideoInfoFilePost> videoInfoFilePostList = this.videoInfoFilePostMapper.selectList(videoInfoFilePostQuery);
		List<VideoInfoFile> videoInfoFileList = CopyTools.copyList(videoInfoFilePostList,VideoInfoFile.class);
		this.videoInfoFileMapper.insertBatch(videoInfoFileList);

		//删除文件
		List<String> filePathList = redisComponent.getDelFileList(videoId);

		if(filePathList!=null)
		{
			for(String path:filePathList) {
				File file = new File(appConfig.getProjectFolder() + Constants.FILE_FOLDER + path);
				if (file.exists()) {
					try {
						FileUtils.deleteDirectory(file);
					} catch (IOException e) {
						log.error("删除文件失败", e);
					}
				}
			}
		}
		redisComponent.cleanDelFileList(videoId);

		//TODO 保存信息到es
		//先写数据库，再写es  因为es没有回滚
		esSearchCompoent.saveDoc(videoInfo);
		esSearchCompoent.updateDoc(videoInfo);
	}

	@Override
	public VideoInfoPost getVideoInfoPostByFileId(String videoId) {
		return this.videoInfoPostMapper.selectByVideoId(videoId);
	}

	@Override
	@GlobalTransactional(rollbackFor =  Exception.class)
	public void transferVideoFile4Db(String videoId, String uploadId, String userId, VideoInfoFilePost updateFilePost) {
		videoInfoFilePostMapper.updateByUploadIdAndUserId(updateFilePost,uploadId,userId);
		VideoInfoFilePostQuery filePostQuery = new VideoInfoFilePostQuery();
		filePostQuery.setVideoId(videoId);
		filePostQuery.setTransferResult(VideoFileTransferResultEnum.FAIL.getStatus());
		Integer failCount = videoInfoFilePostMapper.selectCount(filePostQuery);
		if(failCount>0){
			VideoInfoPost vidoInfoPost = new VideoInfoPost();
			vidoInfoPost.setStatus(VideoStatusEnum.STATUS1.getStatus());
			videoInfoPostMapper.updateByVideoId(vidoInfoPost,videoId);
			return;
		}
		filePostQuery.setTransferResult(VideoFileTransferResultEnum.TRANSFER.getStatus());
		Integer transferCount = videoInfoFilePostMapper.selectCount(filePostQuery);
		if(transferCount==0){
			Integer duration = videoInfoFilePostMapper.sumDuration(videoId);
			VideoInfoPost videoUpdate = new VideoInfoPost();
			videoUpdate.setStatus(VideoStatusEnum.STATUS2.getStatus());
			videoUpdate.setDuration(duration);
			videoInfoPostMapper.updateByVideoId(videoUpdate,videoId);
		}
	}
}