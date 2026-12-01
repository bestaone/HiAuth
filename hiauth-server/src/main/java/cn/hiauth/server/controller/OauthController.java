package cn.hiauth.server.controller;

import cn.hiauth.server.api.dto.account.AccountPwdUpdateDto;
import cn.hiauth.server.config.rest.ResourceApi;
import cn.hiauth.server.entity.Account;
import cn.hiauth.server.service.AccountService;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.commons.R;
import cn.webestar.scms.commons.SysCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@ResourceApi
@RestController
@PreAuthorize("isAuthenticated()")
public class OauthController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountService accountService;

//    @GetMapping("/oauth2/account")
//    public R<?> oauth2UserInfo(){
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        Jwt jwt = (Jwt) auth.getPrincipal();
//        Map<String, Object> claims =jwt.getClaims();
//        Long accountId = (Long) claims.get("accountId");
//        return R.ok(accountId);
//    }

    @PostMapping("/oauth2/account/updatePwd")
    public R<Boolean> updatePwd(@RequestBody @Validated AccountPwdUpdateDto body) {
        // 获取当前用户
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) auth.getPrincipal();
        Map<String, Object> claims = jwt.getClaims();
        Long accountId = (Long) claims.get("accountId");

        // 查询用户，比对密码
        Account account = accountService.getById(accountId);
        Assert.notNull(account, SysCode.biz(1), "用户不存在");
        Assert.isTrue(passwordEncoder.matches(body.getRawPwd(), account.getPwd()), SysCode.biz(2), "原密码错误");

        // 修改密码
        Account change = new Account();
        change.setId(account.getId());
        change.setPwd(passwordEncoder.encode(body.getPwd()));
        boolean ret = accountService.updateById(change);
        return R.ok(ret);
    }

}
