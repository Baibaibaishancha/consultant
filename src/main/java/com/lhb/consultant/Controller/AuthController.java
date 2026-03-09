package com.lhb.consultant.Controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lhb.consultant.dto.LoginRequest;
import com.lhb.consultant.dto.RegisterRequest;
import com.lhb.consultant.entity.User;
import com.lhb.consultant.mapper.UserMapper;
import com.lhb.consultant.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;//加密密码的

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> result = new HashMap<>();

        // 1. 根据用户名查询数据库
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, loginRequest.getUsername())
        );

        // 2. 校验用户是否存在且密码是否正确
        // 注意：数据库里的密码应该是用 passwordEncoder.encode() 加密过的
        if (user != null && passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            // 3. 验证通过，生成“身份证”
            String token = jwtUtils.generateToken(user.getId());

            result.put("code", 200);
            result.put("token", token);
            result.put("username", user.getUsername());
            result.put("msg", "登录成功");
        } else {
            result.put("code", 400);
            result.put("msg", "用户名或密码错误");
        }

        return result;
    }

    // 顺便写一个简单的注册接口，方便你初始化测试账号
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest regRequest) {
        Map<String, Object> result = new HashMap<>();

        // 1. 检查用户名是否已存在
        User existingUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, regRequest.getUsername())
        );
        if (existingUser != null) {
            result.put("code", 400);
            result.put("msg", "用户名已存在");
            return result;
        }

        // 2. 构造 User 对象并填充数据
        User newUser = new User();
        newUser.setUsername(regRequest.getUsername());
        newUser.setPhone(regRequest.getPhone());
        newUser.setCreateTime(LocalDateTime.now()); // 设置当前时间

        // 3. 【最关键】加密密码！
        // 绝对不能存明文，必须用 passwordEncoder 加密后再存入数据库
        String encodedPassword = passwordEncoder.encode(regRequest.getPassword());
        newUser.setPassword(encodedPassword);

        // 4. 存入数据库
        userMapper.insert(newUser);

        result.put("code", 200);
        result.put("msg", "注册成功");
        return result;
    }
}
