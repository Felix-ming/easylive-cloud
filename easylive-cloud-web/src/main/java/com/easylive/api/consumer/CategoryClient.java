package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.CategoryInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Component
@FeignClient(name = Constants.SERVER_NAME_ADMIN)
public interface CategoryClient {

    @RequestMapping("/innerApi/loadAllCategory")
    List<CategoryInfo> loadAllCategory();
}
