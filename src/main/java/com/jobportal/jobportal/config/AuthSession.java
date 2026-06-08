package com.jobportal.jobportal.config;

import com.jobportal.jobportal.exception.UnauthorizedException;
import com.jobportal.jobportal.model.Role;
import jakarta.servlet.http.HttpSession;

public final class AuthSession {

    public static final String USER_ID = "AUTH_USER_ID";
    public static final String USER_ROLE = "AUTH_USER_ROLE";

    private AuthSession() {
    }

    public static Long requireUserId(HttpSession session) {
        Object userId = session.getAttribute(USER_ID);
        if (userId instanceof Long id) {
            return id;
        }
        throw new UnauthorizedException("Please login to continue");
    }

    public static Role requireRole(HttpSession session, Role expectedRole) {
        Object role = session.getAttribute(USER_ROLE);
        if (role instanceof Role currentRole && currentRole == expectedRole) {
            return currentRole;
        }
        throw new UnauthorizedException("Access denied for this role");
    }
}
