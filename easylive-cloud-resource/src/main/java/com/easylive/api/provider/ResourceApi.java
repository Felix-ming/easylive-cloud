package com.easylive.api.provider;


import com.easylive.annotation.Globallntercepter;
import com.easylive.controller.FileController;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.dto.VideoPlayInfoDto;
import com.easylive.entity.enums.DateTimePatternEnum;
import com.easylive.entity.po.VideoInfoFile;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.utils.DateUtil;
import com.easylive.utils.StringTools;
import feign.Response;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.IOException;
import java.util.Date;

@RestController
@RequestMapping(Constants.INNER_API_PREFIX+"/file")
public class ResourceApi {

    @Resource
    private FileController fileController;

    @RequestMapping("/uploadImage")
    @Globallntercepter(checkLogin = true)
    public String uploadImage(@NotNull MultipartFile file, @NotNull Boolean createThumbnail)throws IOException
    {
        return fileController.uploadImageInner(file,createThumbnail);
    }

    @RequestMapping("/getResource")
    void getResource(HttpServletResponse response,@NotEmpty String sourceName) throws Exception {
        fileController.getResource(response, sourceName);
    }


    // 播放视频
    @RequestMapping("/videoResource/{fileId}")
    //TODO
    public void getVideoResource(@PathVariable @NotEmpty String fileId, HttpServletResponse response) throws IOException{
        fileController.videoResource(fileId, response);
    }

    @RequestMapping("/videoResource/{fileId}/{ts}")
    public void getVideoResourceTs(HttpServletResponse response,@PathVariable String fileId, @PathVariable String ts) throws IOException{
        fileController.videoResourceTs(response,fileId,ts);
    }


}
