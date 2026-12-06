package cl.ipss.practicas.security;

import cl.ipss.practicas.dto.response.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Configuración dual de Spring Security:
 * - Cadena 1 (/api/**): stateless con HTTP Basic y respuestas de error JSON.
 * - Cadena 2 (/**): Form Login con sesión web, CSRF y control por perfiles.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final ObjectMapper objectMapper;

    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(basic -> basic.authenticationEntryPoint((request, response, authException) ->
                        escribirErrorJson(request, response, HttpStatus.UNAUTHORIZED,
                                "Credenciales requeridas o inválidas para acceder a la API.")))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                escribirErrorJson(request, response, HttpStatus.UNAUTHORIZED,
                                        "Credenciales requeridas o inválidas para acceder a la API."))
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                escribirErrorJson(request, response, HttpStatus.FORBIDDEN,
                                        "No tienes permisos suficientes para realizar esta operación.")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auditoria/**").hasRole("PROFESOR")
                        .requestMatchers(HttpMethod.PUT, "/api/practicas/**").hasRole("PROFESOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/practicas/**").hasRole("PROFESOR")
                        .requestMatchers(HttpMethod.POST, "/api/empresas/**", "/api/jefes-directos/**").hasRole("PROFESOR")
                        .requestMatchers(HttpMethod.PUT, "/api/empresas/**", "/api/jefes-directos/**").hasRole("PROFESOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/empresas/**", "/api/jefes-directos/**").hasRole("PROFESOR")
                        .requestMatchers("/api/**").hasAnyRole("ESTUDIANTE", "PROFESOR")
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/error/**", "/favicon.ico").permitAll()
                        .requestMatchers("/auditoria/**").hasRole("PROFESOR")
                        .requestMatchers("/practicas/*/editar", "/practicas/*/eliminar").hasRole("PROFESOR")
                        .requestMatchers(HttpMethod.POST, "/practicas/*").hasRole("PROFESOR")
                        .requestMatchers("/empresas/nueva", "/jefes-directos/nuevo").hasRole("PROFESOR")
                        .requestMatchers(HttpMethod.POST, "/empresas", "/jefes-directos").hasRole("PROFESOR")
                        .anyRequest().hasAnyRole("ESTUDIANTE", "PROFESOR")
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/practicas", true)
                        .failureHandler((request, response, exception) -> {
                            request.getSession().setAttribute("loginError", Boolean.TRUE);
                            response.sendRedirect(request.getContextPath() + "/login");
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler((request, response, authentication) -> {
                            request.getSession().setAttribute("logoutSuccess", Boolean.TRUE);
                            response.sendRedirect(request.getContextPath() + "/login");
                        })
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/error/403"));

        return http.build();
    }

    private void escribirErrorJson(HttpServletRequest request,
                                   HttpServletResponse response,
                                   HttpStatus status,
                                   String mensaje) throws IOException {
        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        if (status == HttpStatus.UNAUTHORIZED) {
            response.setHeader("WWW-Authenticate", "Basic realm=\"PracticasProfesionales\"");
        }
        ApiErrorResponse error = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .mensaje(mensaje)
                .ruta(request.getRequestURI())
                .build();
        objectMapper.writeValue(response.getWriter(), error);
    }
}
