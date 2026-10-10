package com.easylive.entity.config;


import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;


@Data
@Configuration
public class AppConfig {
    @Value("${project.folder:}")   
    private String projectFolder;

    @Value("${admin.account:}")
    private String adminacount;

    @Value("${admin.password:}")
    private String password;

    @Value("${howFFmegLog:true}")
    private Boolean showFFmpeg;

    @Value("${es.host.port:127.0.0.1:9200}")
    private String esHostPort;

    @Value("${es.index.video.name:easylive_video}")
    private String esIndexVideoName;

    public Boolean getShowFFmpeglog(){
        return showFFmpeg;

    }
}
