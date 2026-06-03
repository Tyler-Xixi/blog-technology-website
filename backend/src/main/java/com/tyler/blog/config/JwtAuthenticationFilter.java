package com.tyler.blog.config;

import com.tyler.blog.utils.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * JWT认证过滤器，用于拦截请求并验证token
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        
        logger.info("========== JWT过滤器处理请求 ==========");
        logger.info("请求URI: " + requestURI);
        logger.info("请求方法: " + method);
        
        try {
            String authorizationHeader = request.getHeader("Authorization");
            logger.info("Authorization头: " + (authorizationHeader != null ? "存在" : "不存在"));
            
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                String token = authorizationHeader.substring("Bearer ".length());
                logger.info("Token长度: " + token.length());
                
                boolean isValid = jwtUtils.validateToken(token);
                logger.info("Token验证结果: " + isValid);
                
                if (isValid) {
                    Long userId = jwtUtils.getUserIdFromToken(token);
                    logger.info("从Token获取的用户ID: " + userId);
                    
                    if (userId != null) {
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                userId, null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                        );
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContext context = SecurityContextHolder.createEmptyContext();
                        context.setAuthentication(authentication);
                        SecurityContextHolder.setContext(context);
                        logger.info("已设置Authentication到SecurityContext");
                        logger.info("Authentication: " + authentication);
                        logger.info("Authorities: " + authentication.getAuthorities());
                    } else {
                        logger.warn("无法从Token获取用户ID");
                    }
                } else {
                    logger.warn("Token验证失败");
                    SecurityContextHolder.clearContext();
                }
            } else {
                logger.info("没有找到有效的Authorization头");
                SecurityContextHolder.clearContext();
            }
        } catch (Exception e) {
            logger.error("JWT处理异常: " + e.getMessage(), e);
            SecurityContextHolder.clearContext();
        }
        
        logger.info("继续执行过滤链");
        filterChain.doFilter(request, response);
    }
}
