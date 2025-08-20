package com.word_focus.demo.configuration;

import feign.RetryableException;
import feign.Retryer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignClientConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(FeignClientConfiguration.class);

    @Bean
    public Retryer retryer() {
        return new Retryer.Default(1000, 2000, 5) {
            @Override
            public void continueOrPropagate(RetryableException e) {
                logger.warn("Повторная попытка вызова Feign-клиента из-за ошибки: {}", e.getMessage());
                super.continueOrPropagate(e);  // Вызываем родительский метод для продолжения попыток
            }
        };
    }
}


