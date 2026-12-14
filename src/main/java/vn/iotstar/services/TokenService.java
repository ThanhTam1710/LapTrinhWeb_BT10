package vn.iotstar.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.Token;
import vn.iotstar.entity.User;
import vn.iotstar.models.LoginResponse;
import vn.iotstar.models.TokenInfoResponse;
import vn.iotstar.repository.TokenRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    @Transactional
    public void saveUserToken(User user, String accessToken, String refreshToken) {
        LocalDateTime now = LocalDateTime.now();
        Token token = Token.builder()
                .user(user)
                .token(accessToken)
                .refreshToken(refreshToken)
                .tokenType("BEARER")
                .expired(false)
                .revoked(false)
                .createdAt(now)
                .expiresAt(now.plus(jwtService.getExpirationTime(), ChronoUnit.MILLIS))
                .refreshExpiresAt(now.plus(jwtService.getRefreshExpirationTime(), ChronoUnit.MILLIS))
                .build();
        tokenRepository.save(token);
    }

    @Transactional
    public void revokeAllUserTokens(User user) {
        List<Token> validTokens = tokenRepository.findAllValidTokenByUser(user.getId());
        if (validTokens.isEmpty()) {
            return;
        }
        validTokens.forEach(t -> {
            t.setExpired(true);
            t.setRevoked(true);
        });
        tokenRepository.saveAll(validTokens);
    }

    @Transactional
    public void revokeByAccessTokenOrRefreshToken(String accessToken, String refreshToken) {
        if (accessToken != null && !accessToken.isBlank()) {
            tokenRepository.findByToken(accessToken).ifPresent(t -> {
                t.setRevoked(true);
                t.setExpired(true);
                tokenRepository.save(t);
            });
        }
        if (refreshToken != null && !refreshToken.isBlank()) {
            tokenRepository.findByRefreshToken(refreshToken).ifPresent(t -> {
                t.setRevoked(true);
                t.setExpired(true);
                tokenRepository.save(t);
            });
        }
    }

    @Transactional
    public LoginResponse refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("Refresh token không được để trống!");
        }
        Token storedToken = tokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Refresh token trong database!"));

        if (storedToken.isRevoked() || storedToken.isExpired()) {
            throw new IllegalArgumentException("Token đã bị thu hồi (revoked) hoặc hết hạn!");
        }
        if (storedToken.getRefreshExpiresAt() != null
                && storedToken.getRefreshExpiresAt().isBefore(LocalDateTime.now())) {
            storedToken.setExpired(true);
            tokenRepository.save(storedToken);
            throw new IllegalArgumentException("Refresh token đã hết hạn!");
        }

        User user = storedToken.getUser();
        revokeAllUserTokens(user);

        String newAccessToken = jwtService.generateToken(user);
        String newRefreshToken = jwtService.generateRefreshToken();
        saveUserToken(user, newAccessToken, newRefreshToken);

        return LoginResponse.builder()
                .token(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtService.getExpirationTime())
                .tokenType("Bearer")
                .build();
    }

    @Transactional(readOnly = true)
    public List<TokenInfoResponse> getUserTokens(Integer userId) {
        return tokenRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(t -> TokenInfoResponse.builder()
                        .id(t.getId())
                        .tokenPreview(maskToken(t.getToken()))
                        .refreshToken(t.getRefreshToken())
                        .revoked(t.isRevoked())
                        .expired(t.isExpired())
                        .createdAt(t.getCreatedAt())
                        .expiresAt(t.getExpiresAt())
                        .refreshExpiresAt(t.getRefreshExpiresAt())
                        .build())
                .toList();
    }

    private String maskToken(String token) {
        if (token == null || token.length() <= 28) {
            return token;
        }
        return token.substring(0, 16) + "..." + token.substring(token.length() - 10);
    }
}
