package cn.hiauth.client;

import cn.hiauth.client.api.TokenVo;
import cn.hiauth.client.api.UserPwdUpdateDto;
import cn.hutool.core.codec.Base64;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.R;
import cn.webestar.scms.commons.SysCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/")
public class HiAuthClientController {

    @Autowired
    private HiAuthClientProviderProperties authClientProviderProperties;

    @Autowired
    private HiAuthClientRegistrationProperties authClientRegistrationProperties;

    @Autowired
    private HiAuthClientProperties authClientProperties;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired(required = false)
    private SecurityService securityService;

    @GetMapping("/oauth2/login")
    public String login(HttpServletRequest request) {
        String authUrl = authClientProviderProperties.getAuthorizationUri() +
                "?response_type=code" +
                "&client_id=" + authClientRegistrationProperties.getClientId() +
                "&scope=" + String.join(" ", authClientRegistrationProperties.getScope()) +
                "&redirect_uri=" + authClientRegistrationProperties.getRedirectUri();
        return "redirect:" + authUrl;
    }

    @GetMapping("/oauth2/logout")
    public String logout(HttpServletRequest request) {
        String redirectUri = authClientProperties.getAuthSuccessRedirectUri();
        if (!StringUtils.hasText(redirectUri)) {
            redirectUri = authClientRegistrationProperties.getRedirectUri();
        }
        String logoutUrl = authClientProviderProperties.getIssuerUri() + "/unpapi/logoutWithRedirect?redirect_uri=" + redirectUri;
        return "redirect:" + logoutUrl;
    }

    @ResponseBody
    @GetMapping(value = "/oauth2/token")
    public R<TokenVo> getTokenJson(HttpServletRequest request, @RequestParam("code") String code) {
        SessionContext context = auth(code);
        long expireIn = ChronoUnit.SECONDS.between(OffsetDateTime.now(), context.getExpire());
        TokenVo vo = new TokenVo();
        vo.setAccessToken(context.getAccessToken());
        vo.setRefreshToken(context.getRefreshToken());
        vo.setExpireIn((int) expireIn);
        return R.ok(vo);
    }

    @GetMapping(value = "/oauth2/token/redirect")
    public String getTokenHtml(HttpServletRequest request, @RequestParam("code") String code) {
        Assert.notNull(authClientProperties.getAuthSuccessRedirectUri(), SysCode.biz(1), "请先配置参数:hiauth.client.authSuccessRedirectUri");
        String customAuthSuccessRedirectUri = request.getHeader("dev-auth-success-redirect-uri");
        String authSuccessRedirectUri = customAuthSuccessRedirectUri != null ? customAuthSuccessRedirectUri : authClientProperties.getAuthSuccessRedirectUri();
        try {
            SessionContext context = auth(code);
            log.debug("REDIRECT-URI:{}?accessToken={}", authSuccessRedirectUri, context.getAccessToken());
            return "redirect:" + authSuccessRedirectUri + "?accessToken=" + context.getAccessToken();
        } catch (HttpClientErrorException e) {
            log.debug("权限不足，退出重新登陆。");
            return logout(request);
        }
    }

    private SessionContext auth(String code) throws HttpClientErrorException {
        Assert.notEmpty(code, 300001, "code不能为空。");

        Map<?, ?> tokenMap = getTokenByOauthServer(code);
        assert tokenMap != null;
        Assert.isTrue(tokenMap.containsKey("access_token"), 300002, "无法获取accessToken。");
        String accessToken = (String) tokenMap.get("access_token");
        String refreshToken = (String) tokenMap.get("refresh_token");
        String scope = (String) tokenMap.get("scope");
        Integer expireIn = (Integer) tokenMap.get("expires_in");

        Map<?, ?> userinfoMap = getUserInfoByOauthServer(accessToken);

        Long appId = Long.parseLong(userinfoMap.get("appId").toString());
        Long tid = Long.parseLong(userinfoMap.get("tid").toString());
        Long accountId = Long.parseLong(userinfoMap.get("accountId").toString());
        Long userId = Long.parseLong(userinfoMap.get("userId").toString());
        String username = (String) userinfoMap.get("username");
        String phoneNum = (String) userinfoMap.get("phoneNum");
        String avatarUrl = (String) userinfoMap.get("avatarUrl");
        String name = (String) userinfoMap.get("name");
        List<Map<String, String>> authorities = (List<Map<String, String>>) userinfoMap.get("authorities");

        Boolean isTenantAdmin = null;
        if (userinfoMap.containsKey("isTenantAdmin")) {
            isTenantAdmin = (Boolean) userinfoMap.get("isTenantAdmin");
        }

        HiAuthToken token = new HiAuthToken();
        token.setAccessToken(accessToken);
        token.setRefreshToken(refreshToken);
        token.setScope(scope);
        token.setExpire(OffsetDateTime.now().plusSeconds(expireIn));

        //设置认证信息
        Authentication auth = new Authentication();
        auth.setAppId(appId);
        auth.setTid(tid);
        auth.setAccountId(accountId);
        auth.setUsername(username);
        auth.setPhoneNum(phoneNum);
        auth.setAvatarUrl(avatarUrl);
        auth.setUserId(userId);
        auth.setName(name);
        auth.setAuthorities(authorities);
        auth.setIsTenantAdmin(isTenantAdmin);
        //设置用户扩展信息
        if (securityService != null) {
            SecurityUser principal = securityService.loadSecurityUser(auth);
            auth.setPrincipal(principal);
        }

        SessionContext context = new SessionContext(null, authClientProperties.getCachePrefix(), authClientProperties.getCacheExpire());
        context.setToken(token);
        context.setAuth(auth);

        return SessionContextHolder.auth(context);
    }

    @ResponseBody
    @GetMapping(value = "/api/common/userinfo")
    public R<UserinfoVo> userinfo(HttpServletRequest request) {
        Authentication auth = SessionContextHolder.getContext().getAuth();
        return R.ok(UserinfoVo.toVo(auth));
    }

    @ResponseBody
    @PostMapping(value = "/api/common/updatePwd")
    public Map<?, ?> updatePwd(@RequestBody UserPwdUpdateDto body) {
        SessionContext context = SessionContextHolder.getContext();
        HiAuthToken hiAuthToken = context.getToken();
        return updatePwdByOauthServer(hiAuthToken.getAccessToken(), body.getRawPwd(), body.getNewPwd());
    }

    @ResponseBody
    @PostMapping(value = "/api/common/myTenants")
    public R<List<SecurityTenant>> myTenants() {
        Authentication auth = SessionContextHolder.getContext().getAuth();
        List<SecurityTenant> tenants = securityService.loadTenants(auth.getAccountId());
        return R.ok(tenants);
    }

    @ResponseBody
    @PostMapping(value = "/api/common/switchTenant")
    public R<Boolean> switchTenant(@RequestParam("tid") Long tid) {
        return R.ok(securityService.switchTenant(tid));
    }

    private Map<?, ?> getTokenByOauthServer(String code) {
        String basicStr = authClientRegistrationProperties.getClientId() + ":" + authClientRegistrationProperties.getClientSecret();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.add("Authorization", "Basic " + Base64.encode(basicStr.getBytes()));
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("grant_type", "authorization_code");
        map.add("code", code);
        map.add("redirect_uri", authClientRegistrationProperties.getRedirectUri());
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
        return restTemplate.postForObject(authClientProviderProperties.getTokenUri(), request, Map.class);
    }

    private Map<?, ?> getUserInfoByOauthServer(String accessToken) throws HttpClientErrorException {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.add("Authorization", "Bearer " + accessToken);
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
        return restTemplate.postForObject(authClientProviderProperties.getUserInfoUri(), request, Map.class);
    }

    private Map<?, ?> updatePwdByOauthServer(String accessToken, String rawPwd, String newPwd) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + accessToken);
        Map<String, String> map = new HashMap<>(2);
        map.put("rawPwd", rawPwd);
        map.put("pwd", newPwd);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(map, headers);
        return restTemplate.postForObject(authClientProviderProperties.getIssuerUri() + "/oauth2/account/updatePwd", request, Map.class);
    }

}
