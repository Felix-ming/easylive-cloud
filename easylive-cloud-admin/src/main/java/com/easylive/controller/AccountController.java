package com.easylive.controller;

import com.easylive.component.RedisComponent;
import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import com.easylive.utils.StringTools;
import com.wf.captcha.ArithmeticCaptcha;
import com.wf.captcha.SpecCaptcha;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.constraints.NotEmpty;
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
     private RedisComponent redisComponent;

     @Resource
	 private AppConfig appConfig;

	@RequestMapping("/checkCode")
	 //不同客户端的session对象是唯一的
	 public ResponseVO checkCode(HttpSession session)
	 {
		 SpecCaptcha captcha = new SpecCaptcha(100, 42);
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

	@RequestMapping("/login")
	public ResponseVO login(HttpServletResponse response,
							HttpServletRequest request,
							@NotEmpty String account,
							@NotEmpty String password,
							@NotEmpty String checkCodeKey,
							@NotEmpty String checkCode)
	{
		try {
			if (!checkCode.equalsIgnoreCase(redisComponent.getCheckCode(checkCodeKey))) {
				throw new BusinessException("图形验证码不正确");
			}
			if (!account.equals(appConfig.getAdminacount()) || !password.equals(StringTools.encodeMyMD5(appConfig.getPassword()))) {
				throw new BusinessException("账号或密码错误");
			}
			String token = redisComponent.saveTokenInfof4Admin(account);
			saveToken2Cookie(response, token);
			return getSuccessResponseVO(account);

		}finally{
			redisComponent.cleanCheckCode(checkCodeKey);
			Cookie[] cookies = request.getCookies();
			if(cookies!=null) {
				String token = null;
				for (Cookie cookie : cookies) {
					if (cookie.getName().equals(Constants.TOKEN_ADMIN)) {
						token = cookie.getValue();
					}
				}
				if (!StringTools.isEmpty(token)) {
					redisComponent.cleanTokenInfof4Admin(token);
				}
			}
		}
	}
	@RequestMapping("/logout")
	public ResponseVO logout(HttpServletResponse response)
	{
		cleanCookie(response);
		return getSuccessResponseVO(null);
	}


 }