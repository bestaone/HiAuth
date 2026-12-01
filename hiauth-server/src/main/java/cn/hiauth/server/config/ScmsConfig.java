package cn.hiauth.server.config;

import cn.hiauth.server.api.vo.CurrentLoginAccountVo;
import cn.webestar.scms.security.core.SessionRequestPolicy;
import cn.webestar.scms.security.provider.CurrentAccountInfoProvider;
import org.json.JSONObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ScmsConfig {

    @Bean
    public SessionRequestPolicy sessionRequestPolicy() {
        // 后台 API 交给 SCMS，其余页面和 OAuth2 协议入口沿用 Spring Security。
        return new SessionRequestPolicy(false, List.of(new SessionRequestPolicy.AnonymousEndpoint("*", "^(?!/api(?:/|$)).*")), List.of());
    }

    @Bean
    public CurrentAccountInfoProvider currentAccountInfoProvider() {
        return principal -> {
            CurrentLoginAccountVo vo = new CurrentLoginAccountVo();
            vo.setAccountId(principal.accountId());
            vo.setIsSysAdmin(new JSONObject(principal.profile()).optBoolean("isSysAdmin"));
            vo.setTid(principal.tenantId());
            vo.setUserId(principal.userId());
            vo.setName(principal.name());
            vo.setRealName(principal.name());
            vo.setUsername(principal.username());
            vo.setAvatar(principal.avatar());
            vo.getRoles().add(principal.tenantId() == null ? "sysAdmin" : "tenantAdmin");
            return vo;
        };
    }

}
