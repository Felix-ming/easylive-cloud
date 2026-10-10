package com.easylive.component;

import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.SysSettingDto;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.dto.UploadingFileDto;
import com.easylive.entity.dto.VideoPlayInfoDto;
import com.easylive.entity.enums.DateTimePatternEnum;
import com.easylive.entity.po.CategoryInfo;
import com.easylive.entity.po.VideoInfoFilePost;
import com.easylive.redis.RedisUtils;
import com.easylive.utils.DateUtil;
import com.easylive.utils.StringTools;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class RedisComponent {
    @Resource
    private RedisUtils redisUtils;

    @Resource
    private AppConfig appConfig;
    public String saveCheckCode(String code) {
        String checkCodeKey = UUID.randomUUID().toString();
        redisUtils.setex(Constants.REDIS_KEY_CHECK_CODE+checkCodeKey, code,Constants.REDIS_KEY_EXPIRES_ONE_MINUTE*10);
        return checkCodeKey;
    }
    public String getCheckCode(String checkCodeKey) {
        return (String) redisUtils.get(Constants.REDIS_KEY_CHECK_CODE+checkCodeKey);
    }
    public void cleanCheckCode(String checkCodeKey) {
        redisUtils.delete(Constants.REDIS_KEY_CHECK_CODE+checkCodeKey);
    }
    public void saveTokenInfo(ToKenUserInfoDto toKenUserInfoDto) {
        String token = UUID.randomUUID().toString();
        toKenUserInfoDto.setExpireAt(System.currentTimeMillis()+Constants.REDIS_KEY_EXPIRES_ONE_DAY*7);
        toKenUserInfoDto.setToken(token);
        redisUtils.setex(Constants.REDIS_KEY_TOKEN_WEB+token,toKenUserInfoDto,Constants.REDIS_KEY_EXPIRES_ONE_DAY *7);

    }
    public ToKenUserInfoDto getTokenInfo(String token) {
        return (ToKenUserInfoDto) redisUtils.get(Constants.REDIS_KEY_TOKEN_WEB+token);
    }
    public void updateTokenUserInfo(ToKenUserInfoDto toKenUserInfoDto)
    {
        redisUtils.setex(Constants.REDIS_KEY_TOKEN_WEB+toKenUserInfoDto.getToken(),toKenUserInfoDto,Constants.REDIS_KEY_EXPIRES_ONE_DAY *7);
    }


    public String saveTokenInfof4Admin(String account) {
        String token = UUID.randomUUID().toString();
        redisUtils.setex(Constants.REDIS_KEY_TOKEN_ADMIN+token,account,Constants.REDIS_KEY_EXPIRES_ONE_DAY);
        return token;
    }
    public String getTokenInfof4Admin(String token) {
        return (String)redisUtils.get(Constants.REDIS_KEY_TOKEN_ADMIN+token);
    }
    public void cleanToken(String token) {
        redisUtils.delete(Constants.REDIS_KEY_TOKEN_WEB+token);
    }
    public void cleanTokenInfof4Admin(String token) {
        redisUtils.delete(Constants.REDIS_KEY_TOKEN_ADMIN+token);
    }

    public void saveCategoryList(List<CategoryInfo> categoryList) {
        redisUtils.set(Constants.REDIS_KEY_CATEGORY_LIST,categoryList);

    }

    public List<CategoryInfo> getCategoryList() {
        return (List<CategoryInfo>)redisUtils.get(Constants.REDIS_KEY_CATEGORY_LIST);
    }

    public String savePreVideoFileInfo(String userId,String fileName,Integer chunks){
        String uploadId= StringTools.getRandomString(Constants.LENGTH_15);
        UploadingFileDto fileDto = new UploadingFileDto();
        fileDto.setFileName(fileName);
        fileDto.setChunks(chunks);
        fileDto.setUploadId(uploadId);
        fileDto.setChunkIndex(0);
        String day = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMMDD.getPattern());
        String filePath =day+"/"+userId+uploadId;
        String folder = appConfig.getProjectFolder()+Constants.FILE_FOLDER+Constants.FILE_FOLDER_TEMP+filePath;
        File folderFile = new File(folder);
        if(!folderFile.exists()){
            folderFile.mkdirs();
        }
        fileDto.setFilePath(filePath);
        redisUtils.setex(Constants.REDIS_KEY_UPLOADING_FILE+userId+uploadId,fileDto,Constants.REDIS_KEY_EXPIRES_ONE_DAY);
        return uploadId;
    }

    public UploadingFileDto getUploadVideoFile(String userId,String uploadId){
        return (UploadingFileDto) redisUtils.get(Constants.REDIS_KEY_UPLOADING_FILE+userId+uploadId);

    }

    public SysSettingDto getSySettingDto(){
        SysSettingDto sysSettingDto = (SysSettingDto) redisUtils.get(Constants.REDIS_KEY_SYS_SETTING);
        if(sysSettingDto==null){
           sysSettingDto = new SysSettingDto();
        }
        return sysSettingDto;
    }

    public void setSySettingDto(SysSettingDto sysSettingDto){
        redisUtils.set(Constants.REDIS_KEY_SYS_SETTING, sysSettingDto);
    }
    public void updateVideoFileInfo(String userId,UploadingFileDto fileDto){
        redisUtils.setex(Constants.REDIS_KEY_UPLOADING_FILE+userId+fileDto.getUploadId(),fileDto,Constants.REDIS_KEY_EXPIRES_ONE_DAY);
    }
    public void delVideoFileInfo(String userId,String uploadId){
        redisUtils.delete(Constants.REDIS_KEY_UPLOADING_FILE+userId+uploadId);
    }
    //将删除的视频添加进消息队列
    public void addFile2DelQueue(String videoId,List<String> filePathList){
        redisUtils.lpushAll(Constants.REDIS_KEY_FILE_DEL+videoId,filePathList,Constants.REDIS_KEY_EXPIRES_ONE_DAY*7);
        //审核中的视频不能删除
    }
    public List<String> getDelFileList(String videoId)
    {
        return redisUtils.getQueueList(Constants.REDIS_KEY_FILE_DEL+ videoId);
    }

    public void cleanDelFileList(String videoId)
    {
        redisUtils.delete(Constants.REDIS_KEY_FILE_DEL+videoId);
    }
    public void addFile2TransforQueue(List<VideoInfoFilePost> addFileList)
    {
        redisUtils.lpushAll(Constants.REDIS_KEY_QUEUE_TRANSFOR,addFileList,0);
    }

    public VideoInfoFilePost getFileFromTransferQueue(){
        return (VideoInfoFilePost)redisUtils.rpop(Constants.REDIS_KEY_QUEUE_TRANSFOR);
    }


    public Integer reportVideoPlayOnline(String fileId,String deviceId)
    {
        String userPlayOnlineKey = String.format(Constants.REDIS_KEY_VIDEO_PLAY_COUNT_USER,fileId,deviceId);
        String playOnlineCountKey = String.format(Constants.REDIS_KEY_VIDEO_PLAY_COUNT_ONLINE,fileId);
        if(!redisUtils.keyExists(userPlayOnlineKey)) {
            redisUtils.setex(userPlayOnlineKey, 1, Constants.REDIS_KEY_EXPIRES_ONE_SECONDS * 8);
            return redisUtils.incrementex(playOnlineCountKey, Constants. REDIS_KEY_EXPIRES_ONE_SECONDS* 10).intValue();
        }
        redisUtils.expire(userPlayOnlineKey,Constants.REDIS_KEY_EXPIRES_ONE_SECONDS*8);
        redisUtils.expire(playOnlineCountKey,Constants.REDIS_KEY_EXPIRES_ONE_SECONDS*10);
        Integer count = (Integer) redisUtils.get(playOnlineCountKey);
        return count==null?0:count;
    }

    public void decrementPlayOnlineCount(String key)
    {
        redisUtils.decrement(key);
    }

    public void addKeywordCount(String keyword)
    {
        redisUtils.zaddCount(Constants.REDIS_KEY_VIDEO_SEARCH_COUNT,keyword);
    }
    public List<String> getKeywordList(Integer count)
    {
        return redisUtils.getZSetList(Constants.REDIS_KEY_VIDEO_SEARCH_COUNT,count);
    }

    public void addVideoPlay(VideoPlayInfoDto videoPlayInfoDto)
    {
        redisUtils.lpush(Constants.REDIS_KEY_QUEUE_VIDEO_PLAY,videoPlayInfoDto,null);
    }
    public VideoPlayInfoDto getVideoPlayFromVideoPlayQueue()
    {
        return (VideoPlayInfoDto)redisUtils.rpop(Constants.REDIS_KEY_QUEUE_VIDEO_PLAY);
    }
    public void recordVideoPlayCount(String videoId){
        String date = DateUtil.format(new Date(), DateTimePatternEnum.YYYY_MM_DD.getPattern());
        redisUtils.incrementex(Constants.REDIS_KEY_VIDEO_PLAY_COUNT+date+":"+videoId,Constants.REDIS_KEY_EXPIRES_ONE_DAY*2L);
    }
    public Map<String,Integer> getVideoPlayCount(String date)
    {
        Map<String,Integer> videoPlayMap = redisUtils.getBatch(Constants.REDIS_KEY_VIDEO_PLAY_COUNT+date);
        return videoPlayMap;
    }
}
