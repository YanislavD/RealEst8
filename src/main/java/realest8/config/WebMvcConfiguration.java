package realest8.config;


import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


public class WebMvcConfiguration implements WebMvcConfigurer {

    // SecurityFilterChain - начин, по който Spring Security разбира как да се прилага за нашето приложение
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//
//        // authorizeHttpRequests - конфиг. за група от ендпойнти
//        // requestMatchers - достъп до даден ендпойнт
//        // .permitAll() - всеки може да достъпи този ендпойнт
//        // .anyRequest() - всички заявки, които не съм изброил
//        // .authenticated() - за да имаш достъп, трябва да си аутентикиран
//        http
//                .authorizeHttpRequests(matchers -> matchers
//                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
//                        .requestMatchers("/", "/register").permitAll()
//                        .anyRequest().authenticated()
//                )
//                .formLogin(form -> form
//                        .loginPage("/login")
////                        .usernameParameter("username")
////                        .passwordParameter("password")
//                        .defaultSuccessUrl("/home", true)
//                        .failureUrl("/login?error")
//                        .permitAll())
//                .logout(logout -> logout
//                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "GET"))
//                        .logoutSuccessUrl("/")
//                );
//
//        return http.build();
//    }

//@Bean
//public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//    http
//            .authorizeHttpRequests(auth -> auth
//                    .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
//                    .requestMatchers("/", "/register", "/login", "/dashboard").permitAll() // profile вече не е тук
//                    .anyRequest().authenticated() // всичко друго, включително /profile, изисква логин
//            )
//            .csrf(csrf -> csrf.disable())
//            .formLogin(form -> form
//                    .loginPage("/login") // твоята login страница
//                    .defaultSuccessUrl("/profile", true) // след успешен логин праща към /profile
//                    .permitAll()
//            )
//            .logout(logout -> logout
//                    .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "GET"))
//                    .logoutSuccessUrl("/")
//            );
//
//    return http.build();
//}

}
