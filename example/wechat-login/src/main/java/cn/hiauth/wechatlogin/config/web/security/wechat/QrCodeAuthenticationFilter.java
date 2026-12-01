package cn.hiauth.wechatlogin.config.web.security.wechat;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

public class QrCodeAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    public QrCodeAuthenticationFilter() {
        super(PathPatternRequestMatcher.withDefaults().matcher("/wechat/qrcode/doLogin"));
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        String code = request.getParameter("code");
        QrCodeAuthenticationToken authenticationToken = new QrCodeAuthenticationToken(code);
        return this.getAuthenticationManager().authenticate(authenticationToken);
    }

}