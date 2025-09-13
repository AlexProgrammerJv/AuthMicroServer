package ru.AlexProgrammer.Auth.security.Config;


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
import ru.AlexProgrammer.Auth.components.authEntryPointJwt.AuthEntryPointJwt;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class Config {

    private final AuthEntryPointJwt unauthorizedHandler;

    @Autowired
    public Config(AuthEntryPointJwt unauthorizedHandler) {
        this.unauthorizedHandler = unauthorizedHandler;
    }

    // Метод фильтрации запроса
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors().and()                                                    // Включение CORS
                .csrf().disable()                                                // Отключение CSRF (для API)
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(unauthorizedHandler)           // Обработка 401
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)  // Без сессий
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("auth/signup").permitAll()
                        .requestMatchers("auth/signin").permitAll()
                        .anyRequest().authenticated()
                );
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
}


