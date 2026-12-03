package com.example.jwt.filter;

import com.example.jwt.utils.JwtUtil;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// dùng OncePerRequestFilter bất kỳ đường dẫn nào cũng gọi filter này
@Service
public class CustomTokenFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Đăng nhập không cần token cũ (token đó có thể đã hết hạn).
        return request.getServletPath().equals("/auth/sign-in")
                || request.getRequestURI().equals(request.getContextPath() + "/auth/sign-in");
    }


    private final JwtUtil jwtUtil;

    public CustomTokenFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String headerAuthor = request.getHeader("Authorization");
        // nếu headerAuthor khác null và bắt đầu bằng Bearer thì mới đi vào filter này
        if(headerAuthor!=null&&headerAuthor.regionMatches(true, 0, "Bearer ", 0, 7)) {
            // cắt chuỗi token ra khỏi bearer
            String token = headerAuthor.substring(7).trim();
            String data;
            String role;
            try {
                Claims claims = jwtUtil.parseToken(token);
                data = claims.getSubject();
                role = claims.get("role", String.class);
                if (data == null || data.isBlank() || claims.getExpiration() == null) {
                    throw new IllegalArgumentException("Token thiếu subject hoặc expiration");
                }
            } catch (JwtException | IllegalArgumentException exception) {
                // Token sai hoặc hết hạn: không cho request tiếp tục vào controller.
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"Token không hợp lệ hoặc đã hết hạn. Vui lòng đăng nhập lại.\"}");
                return;
            }
            // Subject trong token là email người dùng.
            if(data!=null && !data.isBlank()) {
                SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
                request.setAttribute("data", data);
                List<GrantedAuthority> authorities = role == null || role.isBlank()
                        ? List.of()
                        : List.of(new SimpleGrantedAuthority(role.startsWith("ROLE_") ? role : "ROLE_" + role));
                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(data, null, authorities);
                securityContext.setAuthentication(authenticationToken);
                SecurityContextHolder.setContext(securityContext);
            }
        }
        // Nếu không có token, filter phía sau sẽ kiểm tra quyền truy cập đường dẫn.
        filterChain.doFilter(request, response);

    }
}
