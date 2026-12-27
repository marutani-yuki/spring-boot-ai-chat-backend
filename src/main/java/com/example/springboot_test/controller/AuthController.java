package com.example.springboot_test.controller;

import com.example.springboot_test.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.springboot_test.dto.AuthRequest;
import com.example.springboot_test.dto.AuthResponse;
import com.example.springboot_test.repository.UserRepository;
import com.example.springboot_test.security.AuthUserPrincipal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public AuthController(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder, AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody AuthRequest req, HttpServletRequest request,
            HttpServletResponse response) {

        // 登録処理
        authService.register(req.username(), req.password());

        // 登録後自動ログイン
        SecurityContext context = authService.login(req.username(), req.password());

        // SecurityContextをhttpセッションを保存
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        // SecurityContextから認証ユーザー情報を取得
        AuthUserPrincipal principal = (AuthUserPrincipal) context.getAuthentication().getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new AuthResponse(principal.id(), principal.username()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody AuthRequest req,
            HttpServletRequest request,
            HttpServletResponse response) {

        // ログイン処理
        SecurityContext context = authService.login(
                req.username(),
                req.password());

        // ログイン情報をセッションに保存
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        AuthUserPrincipal principal = (AuthUserPrincipal) context.getAuthentication().getPrincipal();
        return ResponseEntity.ok(new AuthResponse(principal.id(), principal.username()));
    }

    // ログイン中のユーザー情報を取得
    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken
                || !(auth.getPrincipal() instanceof AuthUserPrincipal user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(new AuthResponse(user.id(), user.username()));
    }

}
