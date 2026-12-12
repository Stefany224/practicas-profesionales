package cl.ipss.practicas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.csrf.CsrfException;

// EnableMethodSecurity activa PreAuthorize en el service, asi los permisos se revisan dos veces, en la url y en el metodo
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/error/**").permitAll()
                        .requestMatchers("/practicas/*/editar", "/practicas/*/eliminar", "/auditoria/**").hasRole("PROFESOR")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/practicas", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?salir")
                        .permitAll())
                .exceptionHandling(ex -> ex.accessDeniedHandler(accesoDenegado()));
        return http.build();
    }

    // Un formulario abierto antes de cerrar sesion o de entrar con otra cuenta trae un token CSRF vencido, no es falta de permisos
    private AccessDeniedHandler accesoDenegado() {
        AccessDeniedHandlerImpl paginaError = new AccessDeniedHandlerImpl();
        paginaError.setErrorPage("/error/403");
        return (request, response, ex) -> {
            if (ex instanceof CsrfException) {
                response.sendRedirect(request.getContextPath() + "/login?expirada");
            } else {
                paginaError.handle(request, response, ex);
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
