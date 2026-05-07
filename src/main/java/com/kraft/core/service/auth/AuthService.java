package com.kraft.core.service.auth;

import com.kraft.core.common.error.DuplicateResourceException;
import com.kraft.core.domain.member.Member;
import com.kraft.core.domain.member.MemberRepository;
import com.kraft.core.domain.member.MemberRole;
import com.kraft.core.web.api.auth.AuthTokenResponse;
import com.kraft.core.web.api.auth.LoginRequest;
import com.kraft.core.web.api.auth.MeResponse;
import com.kraft.core.web.api.auth.SignupRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(MemberRepository memberRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthTokenResponse signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("이미 가입된 이메일입니다.");
        }
        String hash = passwordEncoder.encode(request.password());
        Member saved = memberRepository.save(new Member(request.email(), hash, MemberRole.USER));
        String token = jwtTokenProvider.createToken(saved.getId(), saved.getEmail(), saved.getRole());
        return new AuthTokenResponse(token, jwtTokenProvider.getTtlSeconds(), saved.getId(), saved.getEmail(), saved.getRole().name());
    }

    @Transactional(readOnly = true)
    public AuthTokenResponse login(LoginRequest request) {
        Member member = memberRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."));
        if (!passwordEncoder.matches(request.password(), member.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        String token = jwtTokenProvider.createToken(member.getId(), member.getEmail(), member.getRole());
        return new AuthTokenResponse(token, jwtTokenProvider.getTtlSeconds(), member.getId(), member.getEmail(), member.getRole().name());
    }

    @Transactional(readOnly = true)
    public MeResponse me(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
        return new MeResponse(member.getId(), member.getEmail(), member.getRole().name(), member.getCreatedAt());
    }
}
