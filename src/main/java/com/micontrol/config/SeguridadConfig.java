package com.micontrol.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.micontrol.dto.request.DatosCuenta;
import com.micontrol.exception.ErrorApi;
import com.micontrol.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.InvalidCsrfTokenException;
import org.springframework.security.web.csrf.MissingCsrfTokenException;

@Configuration
public class SeguridadConfig {
    @Bean
    PasswordEncoder codificadorContrasena() {
        return new BCryptPasswordEncoder() {
            @Override
            public boolean matches(CharSequence contrasena, String hash) {
                return contrasena != null && contrasena.toString().getBytes(StandardCharsets.UTF_8).length <= 72
                        && super.matches(contrasena, hash);
            }
        };
    }

    @Bean
    UserDetailsService datosSesion(UsuarioRepository usuarios) {
        return email -> usuarios.findByEmail(DatosCuenta.normalizarEmail(email))
                .map(usuario -> User.withUsername(usuario.getId().toString())
                        .password(usuario.getPasswordHash()).roles("USUARIO").disabled(!usuario.isActivo()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales invalidas"));
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http, ObjectMapper json) throws Exception {
        CookieCsrfTokenRepository cookiesCsrf = CookieCsrfTokenRepository.withHttpOnlyFalse();
        cookiesCsrf.setCookieCustomizer(cookie -> cookie.sameSite("Strict"));

        return http
                .csrf(csrf -> csrf.csrfTokenRepository(cookiesCsrf)
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .authorizeHttpRequests(acceso -> acceso
                        .requestMatchers(HttpMethod.GET, "/login.html", "/registro.html", "/css/**",
                                "/js/**", "/assets/**", "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/registro").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .requestCache(cache -> cache.disable())
                .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'self'")))
                .formLogin(login -> login.loginPage("/login.html").loginProcessingUrl("/api/auth/login")
                        .usernameParameter("email").passwordParameter("contrasena")
                        .successHandler((solicitud, respuesta, sesion) -> respuesta.setStatus(204))
                        .failureHandler((solicitud, respuesta, error) -> responder(json, respuesta,
                                HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS",
                                "El correo o la contraseña no son correctos")))
                .logout(logout -> logout.logoutUrl("/api/auth/logout").deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((solicitud, respuesta, sesion) -> respuesta.setStatus(204)))
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint((solicitud, respuesta, error) -> {
                            if (solicitud.getServletPath().startsWith("/api/")) {
                                responder(json, respuesta, HttpStatus.UNAUTHORIZED, "SIN_SESION",
                                        "Inicia sesión para continuar");
                            } else {
                                respuesta.sendRedirect("/login.html");
                            }
                        })
                        .accessDeniedHandler((solicitud, respuesta, error) -> {
                            if (error instanceof MissingCsrfTokenException || error instanceof InvalidCsrfTokenException) {
                                responder(json, respuesta, HttpStatus.FORBIDDEN, "CSRF_INVALIDO",
                                        "No se pudo validar la solicitud. Intenta nuevamente");
                            } else {
                                responder(json, respuesta, HttpStatus.FORBIDDEN, "ACCESO_DENEGADO",
                                        "No tienes permiso para realizar esta acción");
                            }
                        }))
                .build();
    }

    private void responder(ObjectMapper json, HttpServletResponse respuesta, HttpStatus estado,
                           String codigo, String mensaje) throws IOException {
        respuesta.setStatus(estado.value());
        respuesta.setContentType("application/json");
        json.writeValue(respuesta.getOutputStream(), ErrorApi.de(estado, codigo, mensaje));
    }
}
