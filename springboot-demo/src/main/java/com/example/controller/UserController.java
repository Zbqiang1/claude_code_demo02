package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.entity.User;
import com.example.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 用户管理 Controller
 *
 * @author example
 * @since 2026-06-09
 */
@Validated
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ==================== 查询接口 ====================

    /**
     * 分页查询用户列表
     *
     * @param page  页码（默认1）
     * @param size  每页大小（默认10）
     * @param keyword 搜索关键字（可选）
     */
    @GetMapping("/page")
    public Result<Page<User>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<User> result = userService.page(page, size, keyword);
        return Result.success(result);
    }

    /**
     * 查询所有用户
     */
    @GetMapping
    public Result<List<User>> list() {
        List<User> list = userService.listAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable @NotNull(message = "ID不能为空") Long id) {
        User user = userService.getById(id);
        return Result.success(user);
    }

    // ==================== 新增/修改/删除接口 ====================

    /**
     * 新增用户
     *
     * @param user 用户信息
     */
    @PostMapping
    public Result<Void> add(@RequestBody @Valid User user) {
        userService.save(user);
        return Result.success("新增成功", null);
    }

    /**
     * 更新用户
     *
     * @param user 用户信息
     */
    @PutMapping
    public Result<Void> update(@RequestBody @Valid User user) {
        userService.update(user);
        return Result.success("更新成功", null);
    }

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable @NotNull(message = "ID不能为空") Long id) {
        userService.deleteById(id);
        return Result.success("删除成功", null);
    }

    /**
     * 批量删除用户
     *
     * @param ids 用户ID列表
     */
    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody @NotEmpty(message = "ID列表不能为空") List<Long> ids) {
        userService.deleteBatch(ids);
        return Result.success("批量删除成功", null);
    }
}
