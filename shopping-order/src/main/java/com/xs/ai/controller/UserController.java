package com.xs.ai.Controller;

import com.xs.ai.Entity.User;
import com.xs.ai.Config.HttpResult;
import com.xs.ai.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public HttpResult list() {
        List<User> users = userService.findAll();
        return HttpResult.successResult(users);
    }

    @GetMapping("/detail")
    public HttpResult detail(@RequestParam Long id) {
        return HttpResult.successResult(userService.findById(id));
    }

    @PostMapping("/register")
    public HttpResult register(@RequestBody User user) {
        if (userService.findByUsername(user.getUserUsername()) != null) {
            return HttpResult.errorResult("用户名已存在");
        }
        userService.add(user);
        return HttpResult.successResult("注册成功");
    }

    @PostMapping("/login")
    public HttpResult login(@RequestParam String username, @RequestParam String password) {
        User user = userService.login(username, password);
        if (user == null) {
            return HttpResult.errorResult("用户名或密码错误");
        }
        return HttpResult.successResult(user);
    }

    @PutMapping("/update")
    public HttpResult update(@RequestBody User user) {
        // 修改用户名前查重(排除自己)
        if (userService.existsUsername(user.getUserUsername(), user.getUserId())) {
            return HttpResult.errorResult("用户名已存在");
        }
        userService.update(user);
        return HttpResult.successResult("修改成功");
    }

    @DeleteMapping("/delete")
    public HttpResult delete(@RequestParam Long id) {
        userService.delete(id);
        return HttpResult.successResult("删除成功");
    }
}
