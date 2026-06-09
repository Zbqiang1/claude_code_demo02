package com.example.controller;

import com.example.common.BusinessException;
import com.example.common.JwtUtils;
import com.example.common.Result;
import com.example.entity.dto.LoginRequest;
import com.example.entity.dto.LoginResponse;
import com.example.entity.dto.RegisterRequest;
import com.example.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器（登录/注册）
 *
 * @author example
 * @since 2026-06-09
 */
@Tag(name = "认证管理", description = "登录、注册、Token 管理")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    @Operation(summary = "用户登录", description = "使用用户名和密码登录，返回 JWT Token")
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        // 1. 执行认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        // 2. 获取用户信息
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(auth -> "ROLE_" + auth.getAuthority())
                .orElse("ROLE_USER");

        // 3. 通过数据库查询获取用户ID
        Long userId = userService.getUserIdByUsername(request.getUsername());

        // 4. 生成 Token
        String token = jwtUtils.generateToken(userDetails.getUsername(), userId, role);

        // 5. 构建响应
        LoginResponse response = new LoginResponse(token, "Bearer", userDetails.getUsername(), role);
        return Result.success("登录成功", response);
    }

    @Operation(summary = "用户注册", description = "注册新用户，用户名全局唯一")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterRequest request) {
        boolean success = userService.register(request);
        if (!success) {
            throw new BusinessException("注册失败，请稍后重试");
        }
        return Result.success("注册成功，请登录", null);
    }
}
