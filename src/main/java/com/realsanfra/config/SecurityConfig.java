
package com.realsanfra.config;

import com.realsanfra.repository.UsuarioRepository;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public TrocaSenhaFilter trocaSenhaFilter(
            UsuarioRepository usuarioRepository) {

        return new TrocaSenhaFilter(usuarioRepository);
    }

    // Impede o registro duplicado do filtro pelo Spring Boot.
    @Bean
    public FilterRegistrationBean<TrocaSenhaFilter>
    trocaSenhaFilterRegistration(TrocaSenhaFilter filter) {

        FilterRegistrationBean<TrocaSenhaFilter> registration =
                new FilterRegistrationBean<>();

        registration.setFilter(filter);
        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            TrocaSenhaFilter trocaSenhaFilter) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Rotas públicas
                        .requestMatchers(
                                "/login",
                                "/cadastro",
                                "/cadastro/**",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico",
                                "/403"
                        ).permitAll()

                        // Proteção da diretoria
                        .requestMatchers("/diretoria/**")
                        .hasAnyRole("ADMINISTRADOR", "DIRETORIA")

                        // Proteção das operações de jogadores
                        .requestMatchers(
                                "/jogadores/novo",
                                "/jogadores/salvar",
                                "/jogadores/editar/**",
                                "/jogadores/excluir/**"
                        ).hasAnyRole("ADMINISTRADOR", "DIRETORIA")

                        // Demais rotas exigem autenticação
                        .anyRequest().authenticated()
                )

                .exceptionHandling(exception ->
                        exception.accessDeniedPage("/403")
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        http.addFilterAfter(
                trocaSenhaFilter,
                UsernamePasswordAuthenticationFilter.class
        );

        return http.build();
    }
}
