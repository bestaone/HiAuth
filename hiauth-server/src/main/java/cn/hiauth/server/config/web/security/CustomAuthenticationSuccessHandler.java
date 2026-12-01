package cn.hiauth.server.config.web.security;

import cn.hiauth.server.config.web.auth.AuthUser;
import cn.hiauth.server.service.AccountService;
import cn.hiauth.server.service.UserService;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 自定义认证成功处理
 */
@RequiredArgsConstructor
public class CustomAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private static final List<String> IGNORE_URLS = Arrays.asList("/logout?", "/error");

    private final AccountService accountService;
    private final UserService userService;
    private RequestCache requestCache;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws ServletException, IOException {
        if (authentication.getPrincipal() instanceof AuthUser user) {
            accountService.recordLogin(user.getAccountId(), request.getRemoteAddr());
            if (user.getUserId() != null && user.getTid() != null) {
                userService.switchTenant(user.getAccountId(), user.getTid());
            }
        }
        // 上个页面是 logout 则到默认页面
        SavedRequest savedRequest = requestCache.getRequest(request, response);
        if (savedRequest != null && savedRequest.getRedirectUrl() != null) {
            String targetUrl = savedRequest.getRedirectUrl();
            for (String url : IGNORE_URLS) {
                if (targetUrl.contains(url)) {
                    requestCache.removeRequest(request, response);
                    break;
                }
            }
        }
        super.onAuthenticationSuccess(request, response, authentication);
    }

    @Override
    public void setRequestCache(RequestCache requestCache) {
        super.setRequestCache(requestCache);
        this.requestCache = requestCache;
    }

}
