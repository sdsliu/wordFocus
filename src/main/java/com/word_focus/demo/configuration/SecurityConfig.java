//package com.word_focus.demo.configuration;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//
//import static org.springframework.security.config.Customizer.withDefaults;
//
//@Configuration
//public class SecurityConfig {
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//                .authorizeHttpRequests(authz -> authz
//                        .requestMatchers("/public/**").permitAll()  // Разрешить доступ к публичным ресурсам
//                        .anyRequest().authenticated()              // Остальные запросы требуют аутентификации
//                )
//                .formLogin(form -> form                      // Настройка формы логина
//                        .loginPage("/login")                     // Укажите свою кастомную страницу логина, если есть
//                        .permitAll()                             // Разрешить всем доступ к странице логина
//                )
//                .httpBasic(withDefaults());                  // Также поддерживаем HTTP Basic аутентификацию
//
//        return http.build();
//    }
//}
//
//
//
//
