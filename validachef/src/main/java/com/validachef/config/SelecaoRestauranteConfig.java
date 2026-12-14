package com.validachef.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SelecaoRestauranteConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                    throws Exception {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.getAuthorities().stream()
                        .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN_GERAL"))) {
                    HttpSession session = request.getSession(false);
                    if (session == null || session.getAttribute("restauranteSelecionadoId") == null) {
                        response.sendRedirect(request.getContextPath() + "/admin/restaurantes");
                        return false;
                    }
                }
                return true;
            }
        }).addPathPatterns("/dashboard", "/insumos", "/insumos/**", "/lotes", "/lotes/**",
                "/movimentacoes", "/movimentacoes/**");
    }
}
