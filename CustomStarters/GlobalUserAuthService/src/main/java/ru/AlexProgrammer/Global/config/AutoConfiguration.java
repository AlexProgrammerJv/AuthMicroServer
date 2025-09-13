package ru.AlexProgrammer.Global.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.AlexProgrammer.Global.service.userDiteilsService.UserDetailsServiceImpl;

@Configuration
@ConditionalOnClass(UserDetailsServiceImpl.class)
public class AutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public UserDetailsServiceImpl userDetailsService(){
        return new UserDetailsServiceImpl();
    }
}
