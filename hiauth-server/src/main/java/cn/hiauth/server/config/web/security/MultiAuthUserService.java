package cn.hiauth.server.config.web.security;

import cn.hiauth.server.config.props.WechatProperties;
import cn.hiauth.server.config.web.auth.AuthGrantedAuthority;
import cn.hiauth.server.config.web.auth.AuthUser;
import cn.hiauth.server.entity.*;
import cn.hiauth.server.mapper.AppMapper;
import cn.hiauth.server.mapper.UserMapper;
import cn.hiauth.server.mapper.AccountMapper;
import cn.hiauth.server.service.ResourceService;
import cn.hiauth.server.service.Oauth2RegisteredClientService;
import cn.hiauth.server.service.RoleService;
import cn.hutool.json.JSONUtil;
import cn.webestar.scms.commons.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MultiAuthUserService {

    @jakarta.annotation.Resource
    private AccountMapper accountMapper;

    @jakarta.annotation.Resource
    private UserMapper userMapper;

    @jakarta.annotation.Resource
    private AppMapper appMapper;

    @jakarta.annotation.Resource
    private RoleService roleService;

    @jakarta.annotation.Resource
    private ResourceService resourceService;

    @jakarta.annotation.Resource
    private Oauth2RegisteredClientService oauth2RegisteredClientService;

    @jakarta.annotation.Resource
    private RestTemplate restTemplate;

    @jakarta.annotation.Resource
    private WechatProperties wechatProperties;

    public AuthUser loadUserByUsername(String clientId, String username) throws UsernameNotFoundException {
        LambdaQueryWrapper<Account> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Account::getUsername, username);
        Account account = accountMapper.selectOne(queryWrapper);
        Assert.notNull(account, "账号不存在请先注册");
        Oauth2RegisteredClient client = oauth2RegisteredClientService.findByClientId(clientId);
        return loadAuthUser(client, account);
    }

    public AuthUser loadUserByPhoneNum(String clientId, String phoneNum) {
        LambdaQueryWrapper<Account> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Account::getPhoneNum, phoneNum);
        Account account = accountMapper.selectOne(queryWrapper);
        Assert.notNull(account, "账号不存在请先注册");
        Oauth2RegisteredClient client = oauth2RegisteredClientService.findByClientId(clientId);
        return loadAuthUser(client, account);
    }

    public AuthUser loadUserByAccountId(String registeredClientId, Long accountId) {
        Account account = accountMapper.selectById(accountId);
        Assert.notNull(account, "账号不存在请先注册");
        Oauth2RegisteredClient client = oauth2RegisteredClientService.getById(registeredClientId);
        Assert.notNull(client, "用户名或者密码错误");
        return loadAuthUser(client, account);
    }

    public AuthUser loadAuthUser(Oauth2RegisteredClient client, Account account) {
        User user = null;
        Set<AuthGrantedAuthority> authorities = new HashSet<>();
        if (client != null && client.getAppId() != null) {
            App app = appMapper.selectById(client.getAppId());
            Boolean tenantAdminOnly = null;
            if (app != null && app.getExtend() != null && app.getExtend().containsKey("tenantAdminOnly")) {
                tenantAdminOnly = (Boolean) app.getExtend().get("tenantAdminOnly");
            }
            user = userMapper.findOneByAppIdAndAccountId(client.getAppId(), account.getId(), tenantAdminOnly);
            Assert.notNull(user, String.format("不是应用“%s”的用户", client.getClientName()));
            List<Role> roles = roleService.findByUserId(user.getId());
            Set<Long> roleIds = new HashSet<>();
            roles.forEach(i -> roleIds.add(i.getId()));
            if (client.getAppId() != null && !roleIds.isEmpty()) {
                List<Resource> resources = resourceService.findByAppIdAndRoleIds(client.getAppId(), roleIds);
                resources.stream().filter(i -> i.getPermission() != null).forEach(i -> {
                    AuthGrantedAuthority aga = new AuthGrantedAuthority(i.getPermission());
                    aga.setPage(i.getPath());
                    aga.setApi(i.getApi());
                    authorities.add(aga);
                });
            }
        }
        return new AuthUser(client, account, user, authorities);
    }

    public AuthUser loadUserWeChatCode(String clientId, String code) {
        Map<String, Object> tokenMap = getWechatAccessToken(code);
        String unionId = (String) tokenMap.get("unionid");
        LambdaQueryWrapper<Account> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Account::getWxUnionid, unionId);
        Account account = accountMapper.selectOne(queryWrapper);
        Assert.notNull(account, "账号未注册");
        Oauth2RegisteredClient client = oauth2RegisteredClientService.findByClientId(clientId);
        return loadAuthUser(client, account);
    }

    private Map<String, Object> getWechatAccessToken(String code) {
        String appid = wechatProperties.getAppid();
        String appSecret = wechatProperties.getAppSecret();
        String url = String.format("https://api.weixin.qq.com/sns/oauth2/access_token?appid=%s&secret=%s&code=%s&grant_type=authorization_code", appid, appSecret, code);
        String str = restTemplate.getForObject(url, String.class);
        return JSONUtil.toBean(str, Map.class);
    }

    private Map<String, Object> getWechatUserInfo(String accessToken, String openId) {
        String url = String.format("https://api.weixin.qq.com/sns/userinfo?access_token=%s&openid=%s", accessToken, openId);
        String str = restTemplate.getForObject(url, String.class);
        return JSONUtil.toBean(str, Map.class);
    }

}
