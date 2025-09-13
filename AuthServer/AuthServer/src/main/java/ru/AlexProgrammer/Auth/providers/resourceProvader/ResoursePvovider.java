package ru.AlexProgrammer.Auth.providers.resourceProvader;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.AlexProgrammer.Auth.models.user.User;
import ru.AlexProgrammer.Auth.requests.dtos.messageResponse.MessageResponse;
import ru.AlexProgrammer.Auth.requests.dtos.provider.AddUserInResource;
import ru.AlexProgrammer.Auth.requests.dtos.signupRequest.SignUpRequest;
import ru.AlexProgrammer.GlobalServiceJWT.ServiceJWT.ServiceJWT;


@Slf4j
@Component
public class ResoursePvovider {

    private final WebClient webClient;
    private final ServiceJWT serviceJWT;

    @Autowired
    public ResoursePvovider(ReactorLoadBalancerExchangeFilterFunction reactorLoadBalancerExchangeFilterFunction,
                            ServiceJWT serviceJWT) {
         this.webClient = WebClient.builder().filter(reactorLoadBalancerExchangeFilterFunction).build();
         this.serviceJWT = serviceJWT;
    }

    public MessageResponse addUserProvider(User user, SignUpRequest request){
        log.info("Регистрация нового пользователя -> {} в ResourceServer", user.getUsername());
        try {
            MessageResponse response = webClient.post()
                    .uri("http://resource-server/api/resource/adduser")
                    .header("Authorization","Bearer " +
                            serviceJWT.generateToken(user.getId()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(new AddUserInResource(
                            user.getId(),
                            user.getUsername(),
                            request.getEmail(),
                            request.getRole()))
                    .retrieve()
                    .onStatus(status -> status.isError(), clientResponse -> {
                        log.error("Resource server вернул ошибку: HTTP -> {}", clientResponse.statusCode());
                        return clientResponse.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(new RuntimeException(body)));
                    })
                    .bodyToMono(MessageResponse.class)
                    .block();
            if (response == null || response.getMessage().isEmpty()){
                log.error("Ответ от ResourceServer null");
                throw  new RuntimeException("answer ResourceServer is null");
            }
            log.info("Получен ответ от ResourceServer -> {}", response.getMessage());
            return response;
        }catch (Exception e){
            log.error("Не удалось зарегистрировать нового пользователя");
            throw new RuntimeException("Registration new user in ResourceServer is failed", e);
        }
    }
}
