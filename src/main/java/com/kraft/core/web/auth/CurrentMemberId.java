package com.kraft.core.web.auth;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 컨트롤러 메서드 파라미터에서 현재 인증된 회원 ID를 주입받기 위한 마커.
 *
 * <pre>
 * {@code @GetMapping("/me")
 * public MeResponse me(@CurrentMemberId Long memberId) { ... }}
 * </pre>
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface CurrentMemberId {
}
