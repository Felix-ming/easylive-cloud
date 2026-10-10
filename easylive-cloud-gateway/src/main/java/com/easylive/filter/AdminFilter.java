package com.easylive.filter;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.exception.BusinessException;
import com.easylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AdminFilter extends AbstractGatewayFilterFactory {
    private final static String URL_ACCOUNT = "/account";

    private final static String URL_FILE = "/file";
    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            log.info("admin filter");
            ServerHttpRequest request = exchange.getRequest();
            String rawPath = request.getURI().getRawPath();
            log.info("rawPath:{}",rawPath);
            if(rawPath.contains(URL_ACCOUNT)){
                return chain.filter(exchange);
            }
            String token = getToken(request);
            if(rawPath.contains(URL_FILE)){
                token = getTokenFromCookie(request);
            }
            if(StringTools.isEmpty(token)){
                new BusinessException(ResponseCodeEnum.CODE_901);
            }
            return chain.filter(exchange);
        };
    }
    private String getToken(ServerHttpRequest request){
        return request.getHeaders().getFirst(Constants.TOKEN_ADMIN);
    }
    private String getTokenFromCookie(ServerHttpRequest request){
        return request.getCookies().getFirst(Constants.TOKEN_ADMIN).getValue();
    }
}
