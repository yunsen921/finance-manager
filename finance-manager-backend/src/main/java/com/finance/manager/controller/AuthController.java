package com.finance.manager.controller;

import com.finance.manager.entity.User;
import com.finance.manager.repository.UserRepository;
import com.finance.manager.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;

    // 注入服务和仓库
    public AuthController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    // 用户注册接口
    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@RequestBody User user) {
        // 检查用户名是否已存在
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return new ResponseEntity<>(HttpStatus.CONFLICT); // 409 冲突
        }
        // 注册并返回新用户
        User savedUser = userService.registerUser(user);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED); // 201 创建成功
    }

    // 用户登录接口
    @PostMapping("/login")
    public ResponseEntity<User> loginUser(@RequestBody User user) {
        // 验证用户名和密码
        User authenticatedUser = userService.authenticateUser(user.getUsername(), user.getPassword());

        if (authenticatedUser != null) {
            // 登录成功，返回用户信息（注意：实际项目中应返回令牌，这里简化处理）
            return new ResponseEntity<>(authenticatedUser, HttpStatus.OK); // 200 成功
        } else {
            // 登录失败
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED); // 401 未授权
        }
    }
}
