package com.ex2.service;

import com.ex2.dto.LoginRequest;
import com.ex2.dto.LoginResponse;
import com.ex2.dto.RefreshRequest;
import com.ex2.model.Account;
import com.ex2.model.TokenSession;
import com.ex2.repository.AccountRepository;
import com.ex2.repository.TokenSessionRepository;
import com.ex2.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Account account = accountRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!account.isActive()) {
            throw new RuntimeException("Account is inactive");
        }

        if (!passwordEncoder.matches(request.getPassword(), account.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(account);
        String refreshToken = jwtTokenProvider.generateRefreshToken(account);

        TokenSession tokenSession = TokenSession.builder()
                .refreshTokenValue(refreshToken)
                .isRevoked(false)
                .isExpired(false)
                .account(account)
                .build();
        tokenSessionRepository.save(tokenSession);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public LoginResponse refresh(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        TokenSession session = tokenSessionRepository.findByRefreshTokenValue(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token session not found"));

        if (session.isRevoked() || session.isExpired()) {
            throw new RuntimeException("Refresh token is revoked or expired");
        }

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            session.setExpired(true);
            tokenSessionRepository.save(session);
            throw new RuntimeException("Invalid or expired refresh token");
        }

        Account account = session.getAccount();
        String newAccessToken = jwtTokenProvider.generateAccessToken(account);

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public void logout(String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        List<TokenSession> sessions = tokenSessionRepository.findByAccount(account);

        sessions.stream()
                .filter(session -> !session.isRevoked())
                .forEach(session -> {
                    session.setRevoked(true);
                    tokenSessionRepository.save(session);
                });
    }
}
