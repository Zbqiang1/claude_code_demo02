package com.example.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录响应 DTO
 *
 * @author example
 * @since 2026-06-09
 */
@Data
@AllArgsConstructor
public class LoginResponse {

    /** JWT Token */
    private String token;

    /** Token 类型 */
    private String tokenType;

    /** 用户名 */
    private String username;

    /** 角色 */
    private String role;
}
