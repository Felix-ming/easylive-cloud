package com.easylive.controller;

import com.easylive.api.consumer.ResourceClient;
import com.easylive.entity.vo.ResponseVO;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/file")
@Validated
@Slf4j
public class FileController extends ABaseController{

    @Resource
    private ResourceClient resourceClient;
    @RequestMapping("/uploadImage")
    public ResponseVO uploadImage(@NotNull MultipartFile file, @NotNull Boolean createThumbnail) throws Exception {
        return getSuccessResponseVO(resourceClient.uploadImage(file,createThumbnail));
    }

    @RequestMapping("/getResource")
    public void getResource(HttpServletResponse servletResponse,@NotNull String sourceName) throws Exception {
        Response response = resourceClient.getResource(sourceName);
        convertFileResponse2Stream(servletResponse,response);
    }

    @RequestMapping("/videoResource/{fileId}")
    public void getVideoResource(HttpServletResponse servletResponse,@PathVariable String fileId){
        convertFileResponse2Stream(servletResponse,resourceClient.getVideoResource(fileId));
    }

    @RequestMapping("/videoResource/{fileId}/{ts}")
    public void getVideoResourceTs(HttpServletResponse servletResponse,@PathVariable String fileId,@PathVariable String ts){
        convertFileResponse2Stream(servletResponse,resourceClient.getVideoResourceTs(fileId,ts));
    }

}
