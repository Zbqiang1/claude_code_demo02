# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

### Backend (`springboot-demo/`)

```bash
# Compile
mvn compile -f springboot-demo

# Run (port 8080)
mvn spring-boot:run -f springboot-demo

# Package
mvn clean package -DskipTests -f springboot-demo
```

Requires MySQL 8.0+ with database `springboot_demo`. Run `db/schema.sql` first to create tables and seed test data. Default test accounts:
- `admin` / `123456` (ROLE_ADMIN)
- `zhangsan` / `123456` (ROLE_USER)

Requires Redis on `localhost:6379` (can be disabled by removing `spring-boot-starter-data-redis`).

### Frontend (`springboot-demo-frontend/`)

```bash
npm --prefix springboot-demo-frontend install
npm --prefix springboot-demo-frontend run dev     # Dev server on port 8081, proxies /api → :8080
npm --prefix springboot-demo-frontend run build   # Production build to dist/
```

## Architecture

This is a **member management system**: Spring Boot 2.7.18 + JDK 8 backend with Vue 3 frontend.

### Backend Architecture

```
com.example
├── common/               # Cross-cutting: Result<T>, BusinessException, GlobalExceptionHandler, JwtUtils
├── config/               # SecurityConfig, MyBatisPlusConfig, CorsConfig, RedisConfig, SwaggerConfig
├── controller/           # AuthController (/api/auth/*), UserController (/api/users/*)
├── entity/
│   ├── User.java         # MyBatis-Plus entity → table sys_user
│   └── dto/              # LoginRequest, RegisterRequest, LoginResponse (with javax.validation)
├── mapper/               # UserMapper extends BaseMapper<User>
├── security/             # JwtAuthenticationFilter (OncePerRequestFilter), UserDetailsServiceImpl
└── service/
    ├── UserService.java         # Interface
    └── impl/UserServiceImpl.java  # extends ServiceImpl<UserMapper, User>
```

**Key patterns:**
- **UserService** extends `IService<User>` (MyBatis-Plus service layer). Complex queries use `LambdaQueryWrapper`.
- **Logical delete**: `deleted` field (`@TableLogic`), handled automatically by MyBatis-Plus.
- **Time auto-fill**: `createTime` / `updateTime` populated by `MyMetaObjectHandler`.
- **Password**: BCrypt encoded via `PasswordEncoder` in `UserServiceImpl.save()` and `register()`. The update method explicitly nulls password (`user.setPassword(null)`) to avoid re-encoding.
- **Result wrapper**: All controller responses use `Result<T>` with `{ code: 200, message, data, timestamp }`. The frontend Axios interceptor only treats `code === 200` as success.
- **DTO validation**: Uses `javax.validation` (`@NotBlank`, `@Size`, `@Pattern`, `@Email`) on `RegisterRequest`, `LoginRequest`, and `User` entity.
- **Exception handling**: `GlobalExceptionHandler` (`@RestControllerAdvice`) catches `BusinessException`, `MethodArgumentNotValidException`, and generic `Exception`.
- **Strong password policy**: Registration and admin-add-user enforce 8-16 chars with letters + digits + special chars via `@Pattern` + frontend validation.

### Security / Auth Flow

1. `POST /api/auth/register` — public. Validates via `@Valid RegisterRequest`, checks username uniqueness, BCrypt-encodes password.
2. `POST /api/auth/login` — public. Authenticates via Spring Security's `AuthenticationManager`, returns JWT containing `{ userId, username, role }`.
3. All other `/api/**` requests require JWT in `Authorization: Bearer <token>` header.
4. Public endpoints (no auth): `/api/auth/**`, Swagger doc paths `/doc.html`, `/swagger-ui/**`, `/v3/api-docs/**`, `/webjars/**`.
5. Deleting users: backend blocks deleting the currently-authenticated user. Frontend disables delete button for own row.
6. Frontend `localStorage` keys: `token`, `userInfo` (`{ username, role }`), `app-theme`.

### Frontend Architecture

```
src/
├── api/
│   ├── request.js         # Axios instance: baseURL=/api, JWT interceptor, error handler
│   ├── auth.js            # login(), register()
│   └── user.js            # getUserPage, getUserById, addUser, updateUser, deleteUser, deleteUserBatch
├── router/index.js        # Vue Router: /login, /register, / (MainLayout) → /profile, /users
├── stores/
│   ├── user.js            # Pinia: token, userInfo, loginAction, registerAction, logout, updateProfile
│   └── theme.js           # Pinia: theme ('dark'|'light'), persisted to localStorage + <html data-theme>
├── layouts/MainLayout.vue # Sidebar + topbar + <router-view>, theme toggle button
├── views/
│   ├── Login.vue          # Split layout: brand panel + login form
│   ├── Register.vue       # Split layout: brand panel + registration form
│   ├── Profile.vue        # User info display + edit tabs
│   └── Users.vue          # Admin-only: table with search, CRUD dialog, batch delete
└── App.vue                # Root: CSS variables (dark/light theme), Element Plus component overrides
```

**Key patterns:**
- **Theme system**: CSS variables in `App.vue` `:root` (dark) and `[data-theme="light"]` (light). Toggle via `useThemeStore().toggleTheme()`. All components use `var(--xxx)`.
- **Element Plus global overrides**: App.vue contains non-scoped `<style>` that deeply customizes `.el-table`, `.el-dialog`, `.el-message-box`, `.el-pagination`, `.el-descriptions`, etc. for both themes.
- **Router guard**: `router.beforeEach` checks token, redirects unauthenticated users to `/login`, enforces role-based access on `/users`.

### API Surface

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/login` | No | Login, returns JWT |
| POST | `/api/auth/register` | No | Register new user |
| GET | `/api/users/page?page&size&keyword` | Yes | Paginated user list |
| GET | `/api/users` | Yes | All users |
| GET | `/api/users/{id}` | Yes | Single user |
| POST | `/api/users` | Yes | Create user (admin) |
| PUT | `/api/users` | Yes | Update user |
| DELETE | `/api/users/{id}` | Yes | Delete user (logical) |
| DELETE | `/api/users/batch` | Yes | Batch delete |

### Technology Stack

**Backend**: Spring Boot 2.7.18, JDK 8, MyBatis-Plus 3.5.3.1, MySQL 8.0, Spring Security + JWT (jjwt 0.9.1), BCrypt, Spring Data Redis, SpringDoc OpenAPI 1.6.14, Lombok, javax.validation

**Frontend**: Vue 3.4, Vite 5, Element Plus 2.5, Pinia 2.1, Vue Router 4.3, Axios 1.6, Google Fonts (Playfair Display + DM Sans)
