package ru.AlexProgrammer.Auth.controllers;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.AlexProgrammer.Auth.components.userPrincipal.UserPrincipal;
import ru.AlexProgrammer.Auth.models.user.User;
import ru.AlexProgrammer.Auth.providers.resourceProvader.ResoursePvovider;
import ru.AlexProgrammer.Auth.repositoryes.userRepository.UserRepository;
import ru.AlexProgrammer.Auth.requests.dtos.jwtResponse.JWTResponse;
import ru.AlexProgrammer.Auth.requests.dtos.loginRequest.LoginRequest;
import ru.AlexProgrammer.Auth.requests.dtos.messageResponse.MessageResponse;
import ru.AlexProgrammer.Auth.requests.dtos.signupRequest.SignUpRequest;
import ru.AlexProgrammer.GlobalServiceJWT.ServiceJWT.ServiceJWT;


@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ResoursePvovider provider;

    @Autowired
    private ServiceJWT serviceJWT;

    @Autowired
    UserDetailsService userDetailsService;


    // Метод для Аутентификации User
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Аутентификация через Spring Security");
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

            log.info("Сохранение аутентификации в SecurityContext");
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.info("Извлечение UserDetails из authentication");
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            log.info("Генерация JWT");
            String jwt = serviceJWT.generateToken(userPrincipal.getId());
            log.info("Возврат токена клиенту");
            return ResponseEntity.ok(new JWTResponse(jwt));
        }catch (BadCredentialsException e){
            log.error("Аутентификация не удалась!");
        }
        return ResponseEntity.noContent().build();
    }

    //Метод для регистрации new User
    @Transactional
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        try {
            log.info("Проверка, что userName не занят");
            if (userRepository.existsByUsername(signUpRequest.getUsername())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Error: Username уже используется!"));
            }
            log.info("Создание нового пользователя на AuthServer");
            User user = new User(signUpRequest.getUsername(), passwordEncoder.encode(signUpRequest.getPassword()));
            return ResponseEntity.ok(provider.addUserProvider(userRepository.save(user), signUpRequest));
        }catch (Exception e){
            log.error("Не удалось зарегистрировать нового пользователя!");
            throw new RuntimeException("Registration new user in AuthServer is failed", e);
        }
    }
}
