package AlexProgrammer.ru.Client.controllers.profileController;

import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Controller
public class ProfileController {
    private final WebClient webClient;
    private final HttpSession session;

    public ProfileController(HttpSession session,
                             ReactorLoadBalancerExchangeFilterFunction reactorLoadBalancerExchangeFilterFunction) {
        this.webClient = WebClient.builder().filter(reactorLoadBalancerExchangeFilterFunction).build();
        this.session = session;
    }

    @GetMapping("/profile")
    public String getProfile(Model model) {
        String jwt = (String) session.getAttribute("jwt");
        log.info("Оптравка JWT на ResourceServer -> {}",jwt);
        if (jwt == null) {
            log.info("Jwt is null");
            return "redirect:/login-form";
        }
        try {
            String username = webClient.get()
                    .uri("http://resource-server/api/resource/getname")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            model.addAttribute("username", username);
            return "/profile";
        } catch (Exception e) {
            log.info("Exception!");
            return "redirect:/login-form";
        }
    }
}