package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口
 *
 * @author example
 * @since 2026-06-09
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
