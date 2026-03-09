package com.lhb.consultant.config;

import com.lhb.consultant.utils.JwtUtils; // 你之前创建的工具类
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
// 1. 保安伸手拦截：把你的请求头翻开看一眼
        String authHeader = request.getHeader("Authorization");

        // 2. 检查有没有带证件，且格式是不是 Bearer 开头
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // 剥开外壳，只要里面的 token 乱码

            // 3. 鉴定真伪：调用 JwtUtils 解开它
            Claims claims = jwtUtils.getClaimsByToken(token);

            if (claims != null) {
                String userId = claims.getSubject(); // 看到身份证上的名字了！

                // 4. 名单登记：这行最关键！
                // 创建一个“认证通过凭证”，把 userId 放进去
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());

                // 把凭证塞进 SecurityContextHolder (即 ThreadLocal 名单)
                // 这一步之后，大楼里所有的房间（Service/Controller）都承认你是合法的了
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // 5. 放行：去下一道关卡吧
        chain.doFilter(request, response);
    }
}
