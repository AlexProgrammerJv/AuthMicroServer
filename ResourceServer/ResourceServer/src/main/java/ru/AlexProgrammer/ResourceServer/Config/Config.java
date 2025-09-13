package ru.AlexProgrammer.ResourceServer.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import ru.AlexProgrammer.ResourceServer.components.authEntryPointJwt.AuthEntryPointJwt;
import ru.AlexProgrammer.ResourceServer.components.jwtAuthenticationFilter.JWTAuthenticationFilter;
import ru.AlexProgrammer.ResourceServer.services.jwtokenService.JWTokenService;
import ru.AlexProgrammer.ResourceServer.services.userDetailsService.UserDetailsServiceImpl;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class Config {

    private final UserDetailsServiceImpl userDetailsServiceImpl;
    private final JWTokenService jwtTokenService;
    private final AuthEntryPointJwt unauthorizedHandler;

    @Autowired
    public Config(
            UserDetailsServiceImpl userDetailsServiceImpl,
            JWTokenService jwtTokenService,
            AuthEntryPointJwt unauthorizedHandler, JWTAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsServiceImpl = userDetailsServiceImpl;
        this.jwtTokenService = jwtTokenService;
        this.unauthorizedHandler = unauthorizedHandler;
    }

    // Метод фильтрации запроса
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors. disable())                                   // Включение CORS
                .csrf(csrf -> csrf.disable())                                    // Отключение CSRF (для API)
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(unauthorizedHandler)           // Обработка 401
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)  // Без сессий
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/resource/adduser").permitAll()
                        .anyRequest().permitAll()
                );
//        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public JWTAuthenticationFilter jwtAuthenticationFilter() {
        return new JWTAuthenticationFilter(jwtTokenService, userDetailsServiceImpl);
    }
}


