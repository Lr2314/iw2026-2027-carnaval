package com.iwcarnaval.usuario;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static com.vaadin.flow.spring.security.VaadinSecurityConfigurer.vaadin;

/**
 * Configuración de Spring Security para Vaadin 25 (requisito «Control de acceso»).
 *
 * <p>{@code VaadinWebSecurity} desapareció en Vaadin 25: ahora se aplica el
 * {@code VaadinSecurityConfigurer}. La seguridad real se declara en cada vista con
 * {@code @AnonymousAllowed} (pública), {@code @PermitAll} (cualquier usuario autenticado) o
 * {@code @RolesAllowed("ROL")}. Una vista sin anotación queda <b>denegada</b> (seguro por defecto).</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** Codificador de contraseñas: BCrypt, con sal aleatoria incluida en el hash. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Recursos estáticos de la identidad visual: públicos, igual que las vistas del portal.
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/*.css", "/fonts/**", "/icons/**").permitAll());
        http.with(vaadin(), vaadin -> vaadin.loginView(com.iwcarnaval.views.LoginView.class).defaultSuccessUrl("/gestion"));
        return http.build();
    }
}
