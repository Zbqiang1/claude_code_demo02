package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.BusinessException;
import com.example.entity.User;
import com.example.entity.dto.RegisterRequest;
import com.example.mapper.UserMapper;
import com.example.service.UserService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户 Service 实现类
 *
 * @author example
 * @since 2026-06-09
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private PasswordEncoder passwordEncoder;

    // ==================== 认证相关 ====================

    @Override
    public boolean register(RegisterRequest request) {
        // 检查用户名唯一性
        checkUsernameUnique(request.getUsername(), null);

        // 构建用户对象
        User user = new User();
        user.setUsername(request.getUsername());
        // 密码加密存储
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(1);
        user.setRole("ROLE_USER");

        return this.baseMapper.insert(user) > 0;
    }

    @Override
    public Long getUserIdByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        wrapper.select(User::getId);
        User user = this.baseMapper.selectOne(wrapper);
        return user != null ? user.getId() : null;
    }

    // ==================== 查询接口 ====================

    @Override
    public Page<User> page(Integer pageNum, Integer size, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.and(w -> w
                    .like(User::getUsername, keyword)
                    .or()
                    .like(User::getRealName, keyword)
                    .or()
                    .like(User::getPhone, keyword)
            );
        }
        wrapper.orderByAsc(User::getId);

        Page<User> page = new Page<>(pageNum, size);
        return this.baseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<User> listAll() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(User::getId);
        return this.baseMapper.selectList(wrapper);
    }

    @Override
    @Cacheable(value = "user", key = "#id")
    public User getById(Long id) {
        User user = this.baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在，ID: " + id);
        }
        return user;
    }

    // ==================== 增删改接口 ====================

    @Override
    public boolean save(User user) {
        checkUsernameUnique(user.getUsername(), null);
        // 新增时密码不能为空
        if (StringUtils.isBlank(user.getPassword())) {
            throw new BusinessException(400, "密码不能为空");
        }
        // 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (StringUtils.isBlank(user.getRole())) {
            user.setRole("ROLE_USER");
        }
        return this.baseMapper.insert(user) > 0;
    }

    @Override
    @CacheEvict(value = "user", key = "#user.id")
    public boolean update(User user) {
        User exist = this.baseMapper.selectById(user.getId());
        if (exist == null) {
            throw new BusinessException(404, "用户不存在，ID: " + user.getId());
        }
        checkUsernameUnique(user.getUsername(), user.getId());
        // 不更新密码（密码应单独修改）
        user.setPassword(null);
        return this.baseMapper.updateById(user) > 0;
    }

    @Override
    @CacheEvict(value = "user", key = "#id")
    public boolean deleteById(Long id) {
        User exist = this.baseMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(404, "用户不存在，ID: " + id);
        }
        // 不能删除自己
        checkNotSelfDelete(exist.getUsername());
        return this.baseMapper.deleteById(id) > 0;
    }

    @Override
    public boolean deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(400, "请选择要删除的用户");
        }
        // 批量删除中也不能删除自己
        List<User> users = this.baseMapper.selectBatchIds(ids);
        for (User user : users) {
            checkNotSelfDelete(user.getUsername());
        }
        return this.baseMapper.deleteBatchIds(ids) > 0;
    }

    // ==================== 私有方法 ====================

    /**
     * 检查是否为当前登录用户（不允许删除自己）
     */
    private void checkNotSelfDelete(String username) {
        String currentUsername = null;
        try {
            Object principal = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal();
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                currentUsername = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            }
        } catch (Exception ignored) {
            // 无法获取当前用户时跳过检查
        }
        if (currentUsername != null && currentUsername.equals(username)) {
            throw new BusinessException(400, "不能删除自己的账号");
        }
    }

    /**
     * 检查用户名唯一性
     */
    private void checkUsernameUnique(String username, Long excludeId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        if (excludeId != null) {
            wrapper.ne(User::getId, excludeId);
        }
        Long count = this.baseMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在: " + username);
        }
    }
}
