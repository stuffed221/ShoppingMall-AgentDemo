package com.xs.ai.Service.imp;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.xs.ai.Entity.User;
import com.xs.ai.Mapper.UserMapper;
import com.xs.ai.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class UserServiceI implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<User> findAll() {
        return userMapper.selectList(null);
    }

    @Override
    public User findById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User findByUsername(String username) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.eq("user_username", username);
        return userMapper.selectOne(qw);
    }

    @Override
    public User findByPhone(String phone) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.eq(!StringUtils.isEmpty(phone), "user_phone", phone);
        return userMapper.selectOne(qw);
    }

    @Override
    public boolean existsUsername(String username, Long excludeUserId) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.eq("user_username", username);
        if (excludeUserId != null) {
            qw.ne("user_id", excludeUserId);
        }
        return userMapper.selectCount(qw) > 0;
    }

    @Override
    public User login(String username, String password) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.eq("user_username", username)
          .eq("user_password", password);
        return userMapper.selectOne(qw);
    }

    @Override
    public void add(User user) {
        // 仿 demo2:密码加密可加 spring-security-crypto 的 BCrypt,此处简化为明文
        user.setUserCreateTime(now());
        user.setUserUpdateTime(now());
        userMapper.insert(user);
    }

    @Override
    public void update(User user) {
        user.setUserUpdateTime(now());
        userMapper.updateById(user);
    }

    @Override
    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
