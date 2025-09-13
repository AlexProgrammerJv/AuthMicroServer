package ru.AlexProgrammer.ResourceServer.services.roleService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.AlexProgrammer.ResourceServer.models.role.Role;
import ru.AlexProgrammer.ResourceServer.repositoryes.roleRepository.RoleRepository;


import java.util.HashSet;
import java.util.Set;

@Slf4j
@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    // Метод присваивания ролей
    public Set<Role> purposeOfRole(Set<String> rolesFromBody){
        log.info("Проверка наличие ролей");
        Set<Role> roles = new HashSet<>();
        if (rolesFromBody == null) {
            log.info("Роль не установлена");
            Role userRole = roleRepository.findByName(Role.ERole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Error: Роль USER не найдена."));
            roles.add(userRole);
            log.info("Назначение роли по умолчанию -> USER");
        } else {
            rolesFromBody.forEach(role -> {
                switch (role) {
                    case "admin":
                        Role adminRole = roleRepository.findByName(Role.ERole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Роль ADMIN не найдена."));
                        roles.add(adminRole);
                        log.info("Назначение роли -> ADMIN");
                        break;
                    case "mod":
                        Role modRole = roleRepository.findByName(Role.ERole.ROLE_MODERATOR)
                                .orElseThrow(() -> new RuntimeException("Error: Роль MODERATOR не найдена."));
                        roles.add(modRole);
                        log.info("Назначение роли -> MODERATOR");
                        break;
                    default:
                        Role userRole = roleRepository.findByName(Role.ERole.ROLE_USER)
                                .orElseThrow(() -> new RuntimeException("Error: Роль USER не найдена."));
                        log.info("Назначение роли -> USER");
                        roles.add(userRole);
                }
            });
        }
        return roles;
    }
}
