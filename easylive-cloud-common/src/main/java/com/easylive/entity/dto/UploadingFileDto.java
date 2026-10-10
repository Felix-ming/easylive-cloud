package com.easylive.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UploadingFileDto {
    private static final Long serialVersionUID = 844272933084899283L;
    private String uploadId;
    private String fileName;
    //存了多少片
    private Integer chunks;
    //现在是第几片
    private Integer chunkIndex;
    private Long fileSize = 0L;
    private String filePath;

}
