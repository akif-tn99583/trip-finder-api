package com.technonext.tripfinder.security.util;

import com.technonext.tripfinder.security.jwt.DriverUserDetails;
import com.technonext.tripfinder.security.jwt.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final JwtTokenProvider jwtTokenProvider;

    // -------------------- Current Authentication --------------------
    private Authentication getAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.isAuthenticated()) ? auth : null;
    }

    // -------------------- Current JWT --------------------
    public String getCurrentAccessToken() {
        var attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttrs)) return null;

        HttpServletRequest request = servletAttrs.getRequest();
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    public String getCurrentAccessTokenWithBearerPrefix() {
        var attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttrs)) return null;

        HttpServletRequest request = servletAttrs.getRequest();
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header;
        }
        return null;
    }

    // -------------------- Current User Info --------------------
    public String[] getCurrentUserRoles() {
        Authentication auth = getAuthentication();
        if (auth == null) return new String[0];

        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toArray(String[]::new);
    }

    public String getCurrentUserId() {
        DriverUserDetails user = getCurrentUserDetails();
        return (user != null) ? user.getSubjectId() : null;
    }

    public String getCurrentDriverId() {
        return getCurrentUserId();
    }

    public String getCurrentSessionId() {
        DriverUserDetails user = getCurrentUserDetails();
        return (user != null) ? user.getSessionId() : null;
    }

    public String getCurrentDeviceId() {
        DriverUserDetails user = getCurrentUserDetails();
        return (user != null) ? user.getDeviceId() : null;
    }

    public String getCurrentJwtId() {
        DriverUserDetails user = getCurrentUserDetails();
        return (user != null) ? user.getJwtId() : null;
    }

    public Integer getCurrentTokenVersion() {
        DriverUserDetails user = getCurrentUserDetails();
        return (user != null) ? user.getTokenVersion() : null;
    }

    public String getCurrentUserType() {
        DriverUserDetails user = getCurrentUserDetails();
        return (user != null) ? user.getSubjectType() : null;
    }

    public DriverUserDetails getCurrentUserDetails() {
        Authentication auth = getAuthentication();
        if (auth == null || "anonymousUser".equals(auth.getPrincipal())) return null;

        Object principal = auth.getPrincipal();
        return principal instanceof DriverUserDetails details ? details : null;
    }

    public Date getCurrentTokenExpiration() {
        String token = getCurrentAccessToken();
        return (token != null && !token.isBlank()) ? jwtTokenProvider.getExpirationFromToken(token) : null;
    }
}
