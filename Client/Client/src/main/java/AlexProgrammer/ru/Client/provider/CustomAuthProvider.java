package AlexProgrammer.ru.Client.provider;

import AlexProgrammer.ru.Client.dtos.jwtResponse.JWTResponse;
import AlexProgrammer.ru.Client.dtos.loginRequest.LoginRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
public class CustomAuthProvider implements AuthenticationProvider {
    private final WebClient webClient;
    private final HttpSession session;

    @Autowired
    public CustomAuthProvider(WebClient.Builder webClientBuilder,
                              HttpSession session,
                              ReactorLoadBalancerExchangeFilterFunction reactorLoadBalancerExchangeFilterFunction) {
        this.webClient = WebClient.builder().filter(reactorLoadBalancerExchangeFilterFunction).build();
        this.session = session;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        log.info("Аутентификация пользователя через AuthServer: {}", username);

        try {
            JWTResponse jwtResponse = webClient.post()
                    .uri("http://auth-server/auth/signin")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(new LoginRequest(username, password))
                    .retrieve()
                    .onStatus(status -> status.isError(), response -> {
                        log.error("Authserver вернул ошибку: HTTP {}", response.statusCode());
                        return response.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(new RuntimeException(body)));
                    })
                    .bodyToMono(JWTResponse.class)
                    .block();

            if (jwtResponse == null || jwtResponse.getToken() == null) {
                log.error("Ответ от AuthServer null");
                throw new BadCredentialsException("null token response");
            }

            log.info("JWT токен получен для пользователя: {}", username);
            session.setAttribute("jwt", jwtResponse.getToken());

            return new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_USER"))
            );
        } catch (Exception e) {
            log.error("Аутентификация пользователя не удалась!: {}", username, e);
            throw new BadCredentialsException("Authentication failed", e);
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
