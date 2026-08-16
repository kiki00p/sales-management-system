package edu.zstu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final TokenAuthenticationFilter tokenAuthenticationFilter;
    private final AuthenticationEntryPointImpl authenticationEntryPoint;
    private final AccessDeniedHandlerImpl accessDeniedHandler;

    public SecurityConfig(TokenAuthenticationFilter tokenAuthenticationFilter,
                         AuthenticationEntryPointImpl authenticationEntryPoint,
                         AccessDeniedHandlerImpl accessDeniedHandler) {
        this.tokenAuthenticationFilter = tokenAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 启用CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // 关闭CSRF
            .csrf(AbstractHttpConfigurer::disable)
            // 关闭表单登录
            .formLogin(AbstractHttpConfigurer::disable)
            // 关闭HTTP Basic认证
            .httpBasic(AbstractHttpConfigurer::disable)
            // 关闭登出
            .logout(AbstractHttpConfigurer::disable)
            // 设置会话为无状态
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 配置请求权限
            .authorizeHttpRequests(auth -> auth
                // 白名单放行
                .requestMatchers(
                    "/api/login",
                    "/api/file/download",
                    "/api/file/upload",
                    "/api/statistics/**",
                    "/uploads/**",
                    "/doc.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/swagger-resources/**",
                    "/webjars/**"
                ).permitAll()

                // ===== 权限区分：管理员 vs 普通用户 =====

                // 用户管理：只有管理员可以操作
                .requestMatchers("/api/sys-user/**").hasRole("admin")

                // 商品管理：普通用户只能查看(GET)，增删改需要管理员
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/product").hasRole("admin")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/product").hasRole("admin")
                .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/product/**").hasRole("admin")

                // 分类管理：普通用户只能查看(GET)，增删改需要管理员
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/category").hasRole("admin")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/category").hasRole("admin")
                .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/category/**").hasRole("admin")

                // 客户管理：普通用户只能查看(GET)，增删改需要管理员
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/customer").hasRole("admin")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/customer").hasRole("admin")
                .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/customer/**").hasRole("admin")

                // 订单管理：管理员和普通用户都可以增删改查
                // GET请求所有人都可以（下面anyRequest处理）

                // 其他所有请求需要认证
                .anyRequest().authenticated()
            )
            // 添加自定义Token过滤器
            .addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            // 配置异常处理器
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            );
        
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}