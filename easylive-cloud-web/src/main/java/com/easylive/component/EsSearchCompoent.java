package com.easylive.component;


import com.easylive.entity.config.AppConfig;
import com.easylive.entity.dto.VideoInfoEsDto;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.enums.SearchOrderTypeEnum;
import com.easylive.entity.po.UserInfo;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.query.SimplePage;
import com.easylive.entity.query.UserInfoQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.exception.BusinessException;
import com.easylive.mappers.UserInfoMapper;
import com.easylive.utils.CopyTools;
import com.easylive.utils.JsonUtils;
import com.easylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component("esSearchCompoent")
@Slf4j
public class EsSearchCompoent {

    @Resource
    private AppConfig appConfig;

    @Resource
    private RestHighLevelClient restHighLevelClient;
    @Resource
    private UserInfoMapper<UserInfo,UserInfoQuery> userInfoMapper;


    private Boolean isExistIndex() throws Exception
    {
        GetIndexRequest getIndexRequest = new GetIndexRequest(appConfig.getEsIndexVideoName());
        return restHighLevelClient.indices().exists(getIndexRequest, RequestOptions.DEFAULT);
    }
    public void creatIndex()
    {
        try {
            if(isExistIndex())
            {
                return;
            }
            CreateIndexRequest request = new CreateIndexRequest(appConfig.getEsIndexVideoName());
            request.settings("{ \"analysis\": {\n" +
                    "      \"analyzer\": {\n" +
                    "        \"comma\": {\n" +
                    "          \"type\": \"pattern\",\n" +
                    "          \"pattern\": \",\"\n" +
                    "       }\n" +
                    "     }\n" +
                    "   }}", XContentType.JSON);
            request.mapping("{\"properties\": {\n" +
                    "      \"videoId\":{\n" +
                    "        \"type\": \"text\", \n" +
                    "        \"index\": false\n" +
                    "      },\n" +
                    "      \"userId\":{\n" +
                    "       \"type\": \"text\", \n" +
                    "       \"index\": false\n" +
                    "      },\n" +
                    "  \"videoCover\":{\n" +
                    "    \"type\": \"text\", \n" +
                    "    \"index\": false\n" +
                    "  },\n" +
                    "  \"videoName\":{\n" +
                    "    \"type\": \"text\", \n" +
                    "    \"analyzer\": \"ik_max_word\"\n" +
                    "  },\n" +
                    "  \"tags\":{\n" +
                    "    \"type\": \"text\", \n" +
                    "    \"analyzer\": \"comma\"\n" +
                    "  },\n" +
                    "  \"playCount\":{\n" +
                    "    \"type\": \"integer\", \n" +
                    "    \"index\":false\n" +
                    "  },\n" +
                    "  \"danmuCount\":{\n" +
                    "    \"type\": \"integer\", \n" +
                    "    \"index\":false\n" +
                    "  },\n" +
                    "  \"collectCount\":{\n" +
                    "    \"type\": \"integer\", \n" +
                    "    \"index\":false\n" +
                    "  },\n" +
                    "  \"createTime\":{\n" +
                    "    \"type\": \"date\", \n" +
                    "    \"format\": \"yyyy-MM-dd HH:mm:ss\", \n" +
                    "    \"index\": false\n" +
                    "  }\n" +
                    "}}", XContentType.JSON);
            CreateIndexResponse createIndexResponse = restHighLevelClient.indices().create(request, RequestOptions.DEFAULT);
            Boolean asknowledged = createIndexResponse.isAcknowledged();
            if(!asknowledged)
            {
                throw new Exception("创建索引失败");
            }
    } catch (Exception e) {
            log.error("创建索引失败",e);
            throw new BusinessException("初始化失败");
        }
    }

    public void saveDoc(VideoInfo videoInfo)
    {

        try{
            if(docExit(videoInfo.getVideoId())){
                  return;
            }
            VideoInfoEsDto videoInfoEsDto = CopyTools.copy(videoInfo,VideoInfoEsDto.class);
            videoInfoEsDto.setCollectCount(0);
            videoInfoEsDto.setPlayCount(0);
            videoInfoEsDto.setDanmuCount(0);
            IndexRequest request = new IndexRequest(appConfig.getEsIndexVideoName());
            request.id(videoInfoEsDto.getVideoId()).source(JsonUtils.convertObj2Json(videoInfoEsDto), XContentType.JSON);
            restHighLevelClient.index(request, RequestOptions.DEFAULT);
        } catch (Exception e) {
            log.error("保存文档到es失败",e);
            throw new RuntimeException(e);
        }
    }


    private Boolean docExit(String id)throws IOException
    {
        GetRequest getRequest = new GetRequest(appConfig.getEsIndexVideoName(),id);
        GetResponse getResponse = restHighLevelClient.get(getRequest, RequestOptions.DEFAULT);
        return getResponse.isExists();
    }

    //使用反射更新
    public void updateDoc(VideoInfo videoInfo) throws IOException
    {
        try {
            videoInfo.setLastUpdateTime(null);
            videoInfo.setCreateTime(null);
            Map<String,Object> datamap = new HashMap<>();
            Field[] fields = videoInfo.getClass().getDeclaredFields();
            for(Field field: fields)
            {
                String methodName = "get"+ StringTools.upperCaseFirstLetter(field.getName());
                Method method = videoInfo.getClass().getMethod(methodName);
                Object object = method.invoke(videoInfo);
                if(object!=null &&object instanceof String && !StringTools.isEmpty(object.toString())||object!=null&&!(object instanceof Integer))
                {
                    datamap.put(field.getName(),object);
                }
            }
            if(datamap.isEmpty())
            {
                return;
            }
            UpdateRequest updateRequest = new UpdateRequest(appConfig.getEsIndexVideoName(),videoInfo.getVideoId());
            updateRequest.doc(datamap);
            restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);



        } catch (Exception e) {
            log.error("es更新视频失败");
            throw new RuntimeException(e);
        }
    }

//    public void updateDocCount(String videoId,String fieldName,Integer count)
//    {
//        try{
//            UpdateRequest updateRequest = new UpdateRequest(appConfig.getEsIndexVideoName(),videoId);
//            Script script = new Script(ScriptType.INLINE,"painless","ctx._source."+fieldName+"+= params.count", Collections.singletonMap("count",count));
//            updateRequest.script(script);
//            restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
//        }catch (Exception e)
//        {
//            log.error("更新es失败");
//            throw new RuntimeException(e);
//        }
//    }
public void updateDocCount(String videoId, String fieldName, Integer count) {
    try {
        UpdateRequest updateRequest = new UpdateRequest(appConfig.getEsIndexVideoName(), videoId);

        // 创建用于更新的脚本
        Script script = new Script(ScriptType.INLINE, "painless",
                "ctx._source." + fieldName + " += params.count",
                Collections.singletonMap("count", count));
        updateRequest.script(script);

        // 创建用于插入的默认文档
        Map<String, Object> defaultDoc = new HashMap<>();
        defaultDoc.put("videoId", videoId);
        defaultDoc.put(fieldName, count);
        // 可以根据需要添加其他默认字段
        defaultDoc.put("playCount", 0);
        defaultDoc.put("danmuCount", 0);
        defaultDoc.put("collectCount", 0);

        updateRequest.upsert(defaultDoc);

        restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
    } catch (Exception e) {
        log.error("更新es失败，videoId: {}, fieldName: {}, count: {}", videoId, fieldName, count, e);
        throw new RuntimeException(e);
    }
}



    public void delDoc(String videoId)
    {
        DeleteRequest deleteRequest = new DeleteRequest(appConfig.getEsIndexVideoName(),videoId);
        try {
            restHighLevelClient.delete(deleteRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.error("删除es失败");
            throw new RuntimeException(e);
        }
    }
   // TODO 测试
   public PaginationResultVO<VideoInfo> search(Boolean highlight, String keyword, Integer orderType, Integer pageNo, Integer pageSize) {
       // 参数校验
       if (StringTools.isEmpty(keyword)) {
           // 返回空结果而不是null
           return new PaginationResultVO<>(0, pageSize == null ? PageSize.SIZE20.getSize() : pageSize,
                   pageNo == null ? 1 : pageNo, 0, new ArrayList<>());
       }

       try {
           SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
           searchSourceBuilder.query(QueryBuilders.multiMatchQuery(keyword, "videoName", "tags"));

           // 高亮处理
           if (Boolean.TRUE.equals(highlight)) {
               HighlightBuilder highlightBuilder = new HighlightBuilder();
               highlightBuilder.field("videoName");
               highlightBuilder.preTags("<span class='highlight'>");
               highlightBuilder.postTags("</span>");
               searchSourceBuilder.highlighter(highlightBuilder);
           }

           // 排序逻辑修正
           if (orderType != null && orderType.equals(SearchOrderTypeEnum.SCORE.getType())) {
               searchSourceBuilder.sort("_score", SortOrder.DESC);
           } else {
               searchSourceBuilder.sort("_score", SortOrder.DESC); // 默认按相关度排序
           }

           // 分页处理
           pageNo = pageNo == null || pageNo < 1 ? 1 : pageNo;
           pageSize = pageSize == null ? PageSize.SIZE20.getSize() : Math.min(pageSize,100);

           searchSourceBuilder.size(pageSize);
           searchSourceBuilder.from((pageNo - 1) * pageSize);

           SearchRequest searchRequest = new SearchRequest(appConfig.getEsIndexVideoName());
           searchRequest.source(searchSourceBuilder);

           SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
           SearchHits searchHits = searchResponse.getHits();
           long totalCount = searchHits.getTotalHits().value;

           List<VideoInfo> videoInfoList = new ArrayList<>();
           List<String> userIdList = new ArrayList<>();

           for (SearchHit searchHit : searchHits) {
               VideoInfo videoInfo = JsonUtils.convertJson2Obj(searchHit.getSourceAsString(), VideoInfo.class);
               if (videoInfo != null) {
                   // 安全地处理高亮字段
                   if (searchHit.getHighlightFields().get("videoName") != null &&
                           searchHit.getHighlightFields().get("videoName").fragments() != null &&
                           searchHit.getHighlightFields().get("videoName").fragments().length > 0) {
                       videoInfo.setVideoName(searchHit.getHighlightFields().get("videoName").fragments()[0].toString());
                   }
                   userIdList.add(videoInfo.getUserId());
                   videoInfoList.add(videoInfo);
               }
           }

           // 用户信息处理
           if (!userIdList.isEmpty()) {
               UserInfoQuery userInfoQuery = new UserInfoQuery();
               userInfoQuery.setUserIdList(userIdList);
               List<UserInfo> userInfoList = userInfoMapper.selectList(userInfoQuery);
               Map<String, UserInfo> userInfoMap = userInfoList.stream()
                       .collect(Collectors.toMap(UserInfo::getUserId, Function.identity(), (data1, data2) -> data2));

               // 设置昵称
               videoInfoList.forEach(item -> {
                   UserInfo userInfo = userInfoMap.get(item.getUserId());
                   item.setNickName(userInfo != null ? userInfo.getNickName() : "");
               });
           }

           SimplePage page = new SimplePage(pageNo, (int) totalCount, pageSize);
           return new PaginationResultVO<>((int) totalCount, page.getPageSize(), page.getPageNo(), page.getPageTotal(), videoInfoList);

       } catch (Exception e) {
           log.error("es搜索失败, keyword: {}, pageNo: {}, pageSize: {}", keyword, pageNo, pageSize, e);
           // 返回空结果对象而不是null
           return new PaginationResultVO<>(0, pageSize == null ? PageSize.SIZE20.getSize() : pageSize,
                   pageNo == null ? 1 : pageNo, 0, new ArrayList<>());
       }
   }

//    public PaginationResultVO<VideoInfo> search(Boolean highlight,String keyword,Integer orderType,Integer pageNo,Integer pageSize) {
//        try {
//            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
//            searchSourceBuilder.query(QueryBuilders.multiMatchQuery(keyword, "videoName", "tags"));
//            // 高亮
//            if (highlight) {
//                HighlightBuilder highlightBuilder = new HighlightBuilder();
//                highlightBuilder.field("videoName");
//                highlightBuilder.preTags("<span class='highlight'>");
//                highlightBuilder.postTags("</span>");
//                searchSourceBuilder.highlighter(highlightBuilder);
//            }
//            //排序
//            searchSourceBuilder.sort("_score", SortOrder.ASC);
//            if (orderType != null) {
//                searchSourceBuilder.sort("_score", SortOrder.DESC);
//            }
//            pageNo = pageNo == null ? 1 : pageNo;
//            pageSize = pageSize == null ? PageSize.SIZE20.getSize() : pageSize;
//            searchSourceBuilder.size(pageSize);
//            searchSourceBuilder.from((pageNo - 1) * pageSize);
//            SearchRequest searchRequest = new SearchRequest(appConfig.getEsIndexVideoName());
//            searchRequest.source(searchSourceBuilder);
//            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
//            SearchHits searchHits = searchResponse.getHits();
//            Integer totalCount = (int) searchHits.getTotalHits().value;
//            List<VideoInfo> videoInfoList = new ArrayList<>();
//            List<String> userIdList = new ArrayList<>();
//            for (SearchHit searchHit : searchHits) {
//                VideoInfo videoInfo = JsonUtils.convertJson2Obj(searchHit.getSourceAsString(), VideoInfo.class);
//                if(searchHit.getHighlightFields().get("videoName")!=null)
//                {
//                    videoInfo.setVideoName(searchHit.getHighlightFields().get("videoName").fragments()[0].toString());
//                }
//                userIdList.add(videoInfo.getUserId());
//                videoInfoList.add(videoInfo);
//            }
//            UserInfoQuery userInfoQuery = new UserInfoQuery();
//            userInfoQuery.setUserIdList(userIdList);
//            // 通过 user_id 查找 nick_name
//            List<UserInfo> userInfoList = userInfoMapper.selectList(userInfoQuery);
//            Map<String,UserInfo> userInfoMap = userInfoList.stream().collect(Collectors.toMap(item->item.getUserId(), Function.identity(),(data1,data2)->data2));
//            // 把nick_name 赋值回去
//            videoInfoList.forEach(item->{
//                UserInfo userInfo = userInfoMap.get(item.getUserId());
//                item.setNickName(userInfo==null?"":userInfo.getNickName());
//            });
//            SimplePage page = new SimplePage(pageNo,totalCount,pageSize);
//            PaginationResultVO<VideoInfo> paginationResultVO = new PaginationResultVO(totalCount,page.getPageSize(),page.getPageNo(),page.getPageTotal(),videoInfoList);
//            return paginationResultVO;
//        } catch (Exception e) {
//            log.error("es搜索失败");
//        }
//        return null;
//    }
}
