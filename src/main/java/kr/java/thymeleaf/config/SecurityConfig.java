package kr.java.thymeleaf.config;

import jakarta.servlet.DispatcherType;
import kr.java.thymeleaf.service.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                    // jakarta.servlet.DispatcherType
                    .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                    .requestMatchers("/", "/auth/**", "/css/**", "/js/**").permitAll()
                    .requestMatchers("/memo/**").authenticated()
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated()
            )

            .formLogin(form -> form
                    .loginPage("/auth/login")
                    .loginProcessingUrl("/auth/login")
                    .usernameParameter("username")
                    .passwordParameter("password")
                    .defaultSuccessUrl("/", true)
                    .failureUrl("/auth/login?error=true")
                    .permitAll()
            )

            // OAuth2 로그인 설정
            .oauth2Login(oauth2 -> oauth2
                    .loginPage("/auth/login")  // 폼 로그인과 같은 페이지 사용
                    .defaultSuccessUrl("/", true)
                    .failureUrl("/auth/login?error=oauth")
                    // 사용자 정보를 처리할 서비스 등록
                    .userInfoEndpoint(userInfo -> userInfo
                            .userService(customOAuth2UserService)
                    )
            )

            .logout(logout -> logout
                    .logoutUrl("/auth/logout")
                    .logoutSuccessUrl("/")
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID")
                    .permitAll()
            )
            .exceptionHandling(ex -> ex
                    // 인증되지 않은 사용자가 보호된 리소스 접근 시
                    .authenticationEntryPoint(authenticationEntryPoint())
                    // 인증은 되었지만 권한이 없을 때
                    .accessDeniedHandler(accessDeniedHandler())
            );
        ;

        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            // 요청한 URL을 세션에 저장 (로그인 후 원래 페이지로 돌아가기 위해)
            String requestedUrl = request.getRequestURI();
            if (request.getQueryString() != null) {
                requestedUrl += "?" + request.getQueryString();
            }
            request.getSession().setAttribute("REDIRECT_URL", requestedUrl);

            // 로그인 페이지로 리다이렉트
            response.sendRedirect("/auth/login?redirect=true");
        };
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            // 403 에러 페이지로 포워드
//            request.setAttribute("errorMessage", "접근 권한이 없습니다.");
//            request.getRequestDispatcher("/error/403").forward(request, response);
            String errorMessage = URLEncoder.encode("접근 권한이 없습니다.", StandardCharsets.UTF_8);
            response.sendRedirect("/error/403?message=" + errorMessage);
        };
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            String errorMessage;

            if (exception instanceof BadCredentialsException) {
                errorMessage = "아이디 또는 비밀번호가 올바르지 않습니다.";
            } else if (exception instanceof DisabledException) {
                errorMessage = "비활성화된 계정입니다. 관리자에게 문의하세요.";
            } else if (exception instanceof LockedException) {
                errorMessage = "잠긴 계정입니다. 관리자에게 문의하세요.";
            } else {
                errorMessage = "로그인에 실패했습니다.";
            }

            // URL 인코딩하여 파라미터로 전달
            String encodedMessage = URLEncoder.encode(errorMessage, StandardCharsets.UTF_8);
            response.sendRedirect("/auth/login?error=true&message=" + encodedMessage);
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
