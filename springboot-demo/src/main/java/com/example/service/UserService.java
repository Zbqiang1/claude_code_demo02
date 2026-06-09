package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.entity.User;
import com.example.entity.dto.RegisterRequest;

import java.util.List;

/**
 * 用户 Service 接口
 *
 * @author example
 * @since 2026-06-09
 */
public interface UserService {

    /**
     * 用户注册
     *
     * @param request 注册请求
     * @return 是否成功
     */
    boolean register(RegisterRequest request);

    /**
     * 根据用户名获取用户ID
     *
     * @param username 用户名
     * @return 用户ID
     */
    Long getUserIdByUsername(String username);

    /**
     * 分页查询用户列表
     *
     * @param page     页码
     * @param size     每页大小
     * @param keyword  搜索关键字（用户名/真实姓名/手机号）
     * @return 分页结果
     */
    Page<User> page(Integer page, Integer size, String keyword);

    /**
     * 查询所有用户
     *
     * @return 用户列表
     */
    List<User> listAll();

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户
     */
    User getById(Long id);

    /**
     * 新增用户
     *
     * @param user 用户信息
     * @return 是否成功
     */
    boolean save(User user);

    /**
     * 更新用户
     *
     * @param user 用户信息
     * @return 是否成功
     */
    boolean update(User user);

    /**
     * 根据ID删除用户（逻辑删除）
     *
     * @param id 用户ID
     * @return 是否成功
     */
    boolean deleteById(Long id);

    /**
     * 批量删除用户
     *
     * @param ids 用户ID列表
     * @return 是否成功
     */
    boolean deleteBatch(List<Long> ids);
}
