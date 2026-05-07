package com.kraft.core.web.auth;

import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class CurrentMemberIdArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentMemberId.class)
                && Long.class.isAssignableFrom(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter,
                                  ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest,
                                  WebDataBinderFactory binderFactory) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
            throw new CurrentMemberAuthenticationException("인증된 회원 정보가 없습니다.");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof String s && !s.isBlank() && !"anonymousUser".equals(s)) {
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException e) {
                throw new CurrentMemberAuthenticationException("잘못된 인증 주체 형식입니다.");
            }
        }
        throw new CurrentMemberAuthenticationException("인증된 회원 정보가 없습니다.");
    }
}
