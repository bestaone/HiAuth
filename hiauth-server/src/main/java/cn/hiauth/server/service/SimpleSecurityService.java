package cn.hiauth.server.service;

import cn.hiauth.server.entity.Tenant;
import cn.hiauth.server.entity.User;
import cn.hiauth.server.entity.Account;
import cn.hiauth.server.mapper.TenantMapper;
import cn.webestar.scms.commons.Assert;
import cn.webestar.scms.security.AccountIdentity;
import cn.webestar.scms.security.SessionContextHolder;
import cn.webestar.scms.security.SessionPrincipal;
import cn.webestar.scms.security.TokenPair;
import cn.webestar.scms.security.api.AccountLoginDto;
import cn.webestar.scms.security.api.PhoneNumLoginDto;
import cn.webestar.scms.security.core.AccountLoginEvent;
import cn.webestar.scms.security.core.SecurityTenant;
import cn.webestar.scms.security.service.SecurityService;
import cn.webestar.scms.security.service.SessionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SimpleSecurityService implements SecurityService {

    private final AccountService accountService;
    private final UserService userService;
    private final TenantMapper tenantMapper;
    private final SessionService sessions;

    @Override
    public AccountIdentity loadAccount(HttpServletRequest request, AccountLoginDto dto) {
        Account account = accountService.getOne(new LambdaQueryWrapper<Account>().eq(Account::getUsername, dto.getUsername()));
        return new AccountIdentity(loginPrincipal(account), account.getPwd());
    }

    @Override
    public SessionPrincipal loadAccount(HttpServletRequest request, PhoneNumLoginDto dto) {
        Account account = accountService.getOne(new LambdaQueryWrapper<Account>().eq(Account::getPhoneNum, dto.getPhoneNum()));
        SessionPrincipal principal = loginPrincipal(account);
        recordLogin(principal, request.getRemoteAddr());
        return principal;
    }

    @EventListener
    public void onLoginSuccess(AccountLoginEvent.Succeeded event) {
        recordLogin(event.principal(), event.request().getRemoteAddr());
    }

    private void recordLogin(SessionPrincipal principal, String ipAddress) {
        accountService.recordLogin(principal.accountId(), ipAddress);
        if (principal.userId() != null) {
            userService.switchTenant(principal.accountId(), principal.tenantId());
        }
    }

    private SessionPrincipal loginPrincipal(Account account) {
        Assert.notNull(account, 30010, "用户名或者密码错误");
        if (Boolean.TRUE.equals(account.getIsSysAdmin())) {
            return principal(account, null, null);
        }
        User user = userService.lastEnteredTenantAdminByAccountId(account.getId());
        Assert.notNull(user, 30010, "没有可管理的组织");
        return principal(account, user.getTid(), user);
    }

    public List<Tenant> accessibleTenants(Long accountId) {
        Account account = accountService.getById(accountId);
        if (Boolean.TRUE.equals(account.getIsSysAdmin())) {
            return tenantMapper.selectList(new LambdaQueryWrapper<Tenant>().eq(Tenant::getDeleted, false));
        }
        return tenantMapper.findByAccountId(accountId);
    }

    @Override
    public List<SecurityTenant> loadTenants(Long accountId) {
        return accessibleTenants(accountId).stream().map(tenant -> new SecurityTenant(tenant.getId(), tenant.getName())).toList();
    }

    public TokenPair enterTenant(Long tid) {
        Long accountId = SessionContextHolder.require().accountId();
        Assert.isTrue(accessibleTenants(accountId).stream().anyMatch(tenant -> tenant.getId().equals(tid)), 100403, "无权进入该租户");
        User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getAccountId, accountId).eq(User::getTid, tid));
        TokenPair tokens = sessions.createSession(principal(accountService.getById(accountId), tid, user));
        if (user != null) {
            userService.switchTenant(accountId, tid);
        }
        return tokens;
    }

    public TokenPair enterAdminSpace() {
        Account account = accountService.getById(SessionContextHolder.require().accountId());
        Assert.isTrue(Boolean.TRUE.equals(account.getIsSysAdmin()), 100403, "无权进入系统工作台");
        return sessions.createSession(principal(account, null, null));
    }

    private SessionPrincipal principal(Account account, Long tid, User user) {
        String profile = new JSONObject()
                .put("isSysAdmin", Boolean.TRUE.equals(account.getIsSysAdmin()))
                .put("isTenantAdmin", tid != null).toString();
        return new SessionPrincipal(tid, account.getId(), account.getUsername(),
                user == null ? null : user.getId(), account.getName(),
                account.getPhoneNum(), account.getAvatarUrl(), profile);
    }

    @Override
    public TokenPair switchTenant(Long tid) {
        throw new IllegalArgumentException("请使用 /api/adminSpace/tenantMgr/switchTenant 获取新 Token");
    }

    @Override
    public String sendSmsCode(Integer type, String phoneNum, String smsCode) {
        return smsCode;
    }

}
