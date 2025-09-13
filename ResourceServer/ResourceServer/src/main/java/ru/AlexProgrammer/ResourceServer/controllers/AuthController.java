package ru.AlexProgrammer.ResourceServer.controllers;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.AlexProgrammer.ResourceServer.dtos.messageResponse.MessageResponse;
import ru.AlexProgrammer.ResourceServer.dtos.signupRequest.SignUpRequest;
import ru.AlexProgrammer.ResourceServer.models.user.User;
import ru.AlexProgrammer.ResourceServer.repositoryes.userRepository.UserRepository;
import ru.AlexProgrammer.ResourceServer.services.roleService.RoleService;


import java.util.HashSet;


@Slf4j
@RestController
@RequestMapping("/api/resource")
public class AuthController {

    private UserRepository userRepository;

    private RoleService roleService;

    @Autowired
    public AuthController(RoleService roleService,
                          UserRepository userRepository) {
        this.roleService = roleService;
        this.userRepository = userRepository;
    }

    //Метод для регистрации new User
    @PostMapping("/adduser")
    public ResponseEntity<?> addUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        log.info("Проверка, что userName и email не заняты");
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Username уже используется!"));
        }
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email уже используется!"));
        }
        log.info("Создание нового пользователя");
        User user = new User(signUpRequest.getId(),signUpRequest.getUsername(), signUpRequest.getEmail());
        log.info("Назначение ролей(по умолчанию ROLE_USER)");
        user.setRoles(new HashSet<>(roleService.purposeOfRole(signUpRequest.getRole())));
        userRepository.save(user);
        return ResponseEntity.ok(new MessageResponse("Регистрация прошла успешно!"));
    }

    // Метод получения имени пользователя по токену JWT
    @GetMapping("/getname")
    public ResponseEntity<?> getNameUser() {
        log.info("Получаем аутентификацию из SecurityContext (установленного фильтром)");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("Проверка authentication на null и ошибки");
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Error: Ошибка аутентификации!");
        }
        log.info("Извлечение данных пользователя");
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();
        return ResponseEntity.ok(username);
    }
}
