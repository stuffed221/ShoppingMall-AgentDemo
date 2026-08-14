package com.xs.ai.Service;

import com.xs.ai.Entity.User;

import java.util.List;

public interface UserService {

    List<User> findAll();

    User findById(Long id);

    User findByUsername(String username);

    /** 按联系电话(user_phone)查用户,与登录用户名完全独立 */
    User findByPhone(String phone);

    /** 判断用户名是否已存在(排除指定 userId,用于修改时查重) */
    boolean existsUsername(String username, Long excludeUserId);

    User login(String username, String password);

    void add(User user);

    void update(User user);

    void delete(Long id);
}
