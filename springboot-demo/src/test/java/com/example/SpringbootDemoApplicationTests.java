package com.example;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class SpringbootDemoApplicationTests {

    @Autowired
    private UserMapper userMapper;

    @Test
    void contextLoads() {
        // 验证 Spring 上下文加载正常
    }

    @Test
    void testSelectAll() {
        List<User> users = userMapper.selectList(null);
        System.out.println("用户总数: " + users.size());
        users.forEach(u -> System.out.println(u.getUsername() + " - " + u.getRealName()));
    }
}
