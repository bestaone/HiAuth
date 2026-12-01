package cn.hiauth.server.config.web.security.wechat;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Collections;

public class QrCodeAuthenticationToken extends AbstractAuthenticationToken {

    private static final long serialVersionUID = 1L;
    private final Object principal;
    private String clientId;
    private String code;

    public QrCodeAuthenticationToken(String clientId, String code) {
        super(Collections.emptyList());
        this.principal = code;
        this.clientId = clientId;
        this.code = code;
        setAuthenticated(false);
    }

    public QrCodeAuthenticationToken(Object principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        super.setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return code;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    public String getClientId() {
        return clientId;
    }

}
