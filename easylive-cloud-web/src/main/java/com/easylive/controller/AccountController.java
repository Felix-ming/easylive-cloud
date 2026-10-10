package com.easylive.controller;

import com.easylive.component.RedisComponent;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.ToKenUserInfoDto;
import com.easylive.entity.dto.UserCountInfoDto;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import com.easylive.service.UserInfoService;
import com.wf.captcha.ArithmeticCaptcha;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户信息 Controller
 */
@Slf4j
@RestController
@RequestMapping("/account")
public class AccountController extends ABaseController {
     @Resource
	 private UserInfoService userInfoService;

     @Resource
     private RedisComponent redisComponent;

	@RequestMapping("/checkCode")
	 //不同客户端的session对象是唯一的
	 public ResponseVO checkCode(HttpSession session)
	 {
		 ArithmeticCaptcha captcha = new ArithmeticCaptcha(100, 42);
		 String code = captcha.text();
		 //redist.set
//		 session.setAttribute("checkCode", code);
//		 String checkCodeBase64 = captcha.toBase64();
//		 return getSuccessResponseVO(checkCodeBase64);
         String checkCodeKey = redisComponent.saveCheckCode(code);
		 String checkCodeBase64 = captcha.toBase64();
		 Map<String, String> result = new HashMap<String, String>();
		 result.put("checkCode", checkCodeBase64);
		 result.put("checkCodeKey", checkCodeKey);
		 return getSuccessResponseVO(result);
	 }

	 @RequestMapping("/register")
	public ResponseVO register(@NotEmpty @Email @Size(max=150)String email,
							   @NotEmpty @Size(max=20) String nickName,
							   @NotEmpty @Pattern(regexp = Constants.REGEX_PASSWORD) String registerPassword,
							   @NotEmpty String checkCodeKey,
							   @NotEmpty String checkCode)
	 {

		 try{
			 if(!checkCode.equalsIgnoreCase(redisComponent.getCheckCode(checkCodeKey))){
				 throw new BusinessException("图形验证码不正确");
			 }
			 userInfoService.register(email, nickName, registerPassword);

			 return getSuccessResponseVO(null);

		 }finally{
			 redisComponent.cleanCheckCode(checkCodeKey);
		 }
	 }
	@RequestMapping("/login")
	public ResponseVO login(HttpServletResponse response,
							@NotEmpty @Email String email,
							@NotEmpty String password,
							@NotEmpty String checkCodeKey,
							@NotEmpty String checkCode)
	{
		try{
			if(!checkCode.equalsIgnoreCase(redisComponent.getCheckCode(checkCodeKey))){
				throw new BusinessException("图形验证码不正确");
			}
			String ip = getIpAddr();
			ToKenUserInfoDto toKenUserInfoDto = userInfoService.login(email, password, ip);
            saveToken2Cookie(response,toKenUserInfoDto.getToken());

			return getSuccessResponseVO(toKenUserInfoDto);

		}finally{
			//TODO
			redisComponent.cleanCheckCode(checkCodeKey);
		}
	}
	@RequestMapping("/autoLogin")
	public ResponseVO autoLogin(HttpServletResponse response)
	{
		ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
		if(toKenUserInfoDto==null)
		{
			return getSuccessResponseVO(null);
		}
		if(toKenUserInfoDto.getExpireAt()-System.currentTimeMillis()<Constants.REDIS_KEY_EXPIRES_ONE_DAY)
		{
			redisComponent.saveTokenInfo(toKenUserInfoDto);
			saveToken2Cookie(response,toKenUserInfoDto.getToken());
		}
		//TODO 设置 粉丝数 关注数 硬币数
		return getSuccessResponseVO(toKenUserInfoDto);
	}
	
	@RequestMapping("/logout")
	public ResponseVO logout(HttpServletResponse response)
	{
		cleanCookie(response);
		return getSuccessResponseVO(null);
	}
	@RequestMapping("/getUserCountInfo")
	public ResponseVO getUserCountInfo(){
		ToKenUserInfoDto toKenUserInfoDto = getToKenUserInfoDto();
		UserCountInfoDto userCountInfoDto = userInfoService.getUserCountInfo(toKenUserInfoDto.getUserId());
		return getSuccessResponseVO(userCountInfoDto);
	}
}