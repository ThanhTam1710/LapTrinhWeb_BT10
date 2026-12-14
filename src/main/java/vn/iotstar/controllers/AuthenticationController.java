package vn.iotstar.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import vn.iotstar.entity.User;
import vn.iotstar.models.LoginResponse;
import vn.iotstar.models.LoginUserModel;
import vn.iotstar.models.RefreshTokenRequest;
import vn.iotstar.models.RegisterUserModel;
import vn.iotstar.services.AuthenticationService;
import vn.iotstar.services.JwtService;
import vn.iotstar.services.TokenService;

import java.util.Map;

@RequestMapping("/auth")
@RestController
public class AuthenticationController {
    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    private final TokenService tokenService;

    public AuthenticationController(JwtService jwtService,
                                    AuthenticationService authenticationService,
                                    TokenService tokenService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
        this.tokenService = tokenService;
    }

    @PostMapping("/signup")
    @Transactional
    public ResponseEntity<User> register(@RequestBody RegisterUserModel registerUser) {
        User registeredUser = authenticationService.signup(registerUser);
        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    @Transactional
    public ResponseEntity<LoginResponse> authenticate(@RequestBody LoginUserModel loginUser) {
        User authenticatedUser = authenticationService.authenticate(loginUser);
        String jwtToken = jwtService.generateToken(authenticatedUser);
        String refreshToken = jwtService.generateRefreshToken();

        tokenService.revokeAllUserTokens(authenticatedUser);
        tokenService.saveUserToken(authenticatedUser, jwtToken, refreshToken);

        LoginResponse loginResponse = LoginResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getExpirationTime())
                .tokenType("Bearer")
                .build();

        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<LoginResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(tokenService.refreshToken(request.getRefreshToken()));
    }

    @PostMapping({"/revoke", "/logout"})
    public ResponseEntity<Map<String, String>> revokeToken(
            HttpServletRequest request,
            @RequestBody(required = false) RefreshTokenRequest body) {
        String authHeader = request.getHeader("Authorization");
        String accessToken = (authHeader != null && authHeader.startsWith("Bearer "))
                ? authHeader.substring(7)
                : null;
        String refreshToken = (body != null) ? body.getRefreshToken() : null;

        tokenService.revokeByAccessTokenOrRefreshToken(accessToken, refreshToken);
        return ResponseEntity.ok(Map.of("message", "Đã thu hồi (revoke) token thành công!"));
    }
}
