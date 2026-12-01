package cn.hiauth.server.config.web.auth;

import cn.hiauth.server.entity.User;
import cn.hiauth.server.entity.Oauth2RegisteredClient;
import cn.hiauth.server.entity.Account;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Data
@JsonDeserialize(using = AuthUserDeserializer.class)
public class AuthUser implements UserDetails, CredentialsContainer {

    private Long appId;
    private Long tid;
    private Long accountId;
    private Long userId;
    private String name;
    private String username;
    private String password;
    private String phoneNum;
    private String avatarUrl;
    private Collection<AuthGrantedAuthority> authorities;
    private Boolean isTenantAdmin;
    private Boolean isSysAdmin;

    public AuthUser() {
    }

    public AuthUser(final Oauth2RegisteredClient client, final Account account, final User user, final Collection<AuthGrantedAuthority> authorities) {
        if (client != null) {
            this.appId = client.getAppId();
        }
        if (user != null) {
            this.userId = user.getId();
            this.tid = user.getTid();
            this.isTenantAdmin = user.getIsTenantAdmin();
        }
        this.accountId = account.getId();
        this.name = account.getName();
        this.username = account.getUsername();
        this.password = account.getPwd();
        this.phoneNum = account.getPhoneNum();
        this.avatarUrl = account.getAvatarUrl();
        this.isSysAdmin = account.getIsSysAdmin();
        this.authorities = authorities;
    }

    public AuthUser(Long appId, Long tid, Long accountId, Long userId, String name, String username, String password, String phoneNum, String avatarUrl, Boolean isSysAdmin, Collection<AuthGrantedAuthority> authorities, Boolean isTenantAdmin) {
        this.appId = appId;
        this.tid = tid;
        this.accountId = accountId;
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
        this.phoneNum = phoneNum;
        this.avatarUrl = avatarUrl;
        this.isSysAdmin = isSysAdmin;
        this.authorities = authorities;
        this.isTenantAdmin = isTenantAdmin;
    }

    @Override
    public void eraseCredentials() {
        this.password = null;
    }

    @Override
    public Collection<AuthGrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
