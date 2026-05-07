package com.kraft.core.web.auth;

import org.springframework.security.core.AuthenticationException;

public class CurrentMemberAuthenticationException extends AuthenticationException {
    public CurrentMemberAuthenticationException(String msg) {
        super(msg);
    }
}
