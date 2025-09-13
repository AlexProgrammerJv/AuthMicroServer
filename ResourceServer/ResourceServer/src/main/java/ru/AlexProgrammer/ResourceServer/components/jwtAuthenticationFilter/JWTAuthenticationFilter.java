package ru.AlexProgrammer.ResourceServer.components.jwtAuthenticationFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.AlexProgrammer.ResourceServer.services.jwtokenService.JWTokenService;
import ru.AlexProgrammer.ResourceServer.services.userDetailsService.UserDetailsServiceImpl;


import java.io.IOException;

@Slf4j
@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private final JWTokenService jwtTokenService;
    private final UserDetailsServiceImpl userDetailsServiceImpl;

    @Autowired
    public JWTAuthenticationFilter(JWTokenService jwtTokenService,
                                   UserDetailsServiceImpl userDetailsServiceImpl) {
        this.jwtTokenService = jwtTokenService;
        this.userDetailsServiceImpl = userDetailsServiceImpl;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        boolean shouldSkip = path.startsWith("//api/resource/adduser");
        log.info("Фильтр пропускает запросы {}: {}", path, shouldSkip);
        return shouldSkip;
    }

    //Метод фильтрации JWT токена
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            log.info("Проерка токена на валидность и null");
            String jwt = parseJwt(request);
            if (jwt != null && jwtTokenService.validateToken(jwt)) {
                // Получение ID пользователя из токена
                Long userId = jwtTokenService.getUserIdFromJWT(jwt);

                // Загружаем UserDetails (данные пользователя)
                log.info("Загрузка UserDetails");
                UserDetails userDetails = userDetailsServiceImpl.loadUserById(userId);

                log.info("Создание объекта аутентификации");
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                log.info("Сохранение аутентификации в SecurityContext");
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            log.error("Невозможно сохранить аутентификацию", e);
        }
        filterChain.doFilter(request, response);
    }

    //Метод для извлечения JWT из заголовка Authorization
    private String parseJwt(HttpServletRequest request) {
        log.info("Извлечение JWT из заголовка");
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            log.info("JWT успешно извлечен!");
            return headerAuth.substring(7);
        }
        log.error("Error: JWT в заголовке отсутствует!");
        return null;
    }
}
