package AlexProgrammer.ru.Client.controllers.authController;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
public class AuthController {

    private final AuthenticationManager authenticate;

    @GetMapping("/login-form")
    public String showLoginForm() {
        return "login-form";
    }

    public AuthController(AuthenticationManager authenticate) {
        this.authenticate = authenticate;
    }

    @PostMapping("/perform-login")
    public String performLogin(
            @RequestParam String username,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        log.info("Попытка входа в систему пользователем: {}", username);

        try {
            Authentication authentication = new UsernamePasswordAuthenticationToken(username, password);
            Authentication authenticated = authenticate.authenticate(authentication);
            log.info("Успешная аутентификая для пользователя: {}", authenticated.getName());
            return "/profile";
        } catch (AuthenticationException e) {
            log.error("Не удачная аутентификая для пользователя: {}", username, e);
            redirectAttributes.addAttribute("error", true);
            return "redirect:/login-form";
        }
    }
}
