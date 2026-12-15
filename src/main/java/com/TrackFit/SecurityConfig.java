package com.TrackFit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;

import com.TrackFit.domain.Ruta;
import com.TrackFit.service.RutaService;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, @Lazy RutaService rutaService) throws Exception {
        var rutas = rutaService.getRutas();

        // Agrupa los roles por cada patrón de ruta y ordena rutas específicas antes de comodines (/**)
        List<String> rutasPublicas = new ArrayList<>();
        Map<String, List<String>> rutasPorRol = new LinkedHashMap<>();

        for (Ruta ruta : rutas) {
            if (!ruta.isRequiereRol()) {
                rutasPublicas.add(ruta.getRuta());
            } else if (ruta.getRol() != null) {
                rutasPorRol.computeIfAbsent(ruta.getRuta(), k -> new ArrayList<>())
                        .add(ruta.getRol().getRol());
            }
        }

        List<Map.Entry<String, List<String>>> rutasOrdenadas = new ArrayList<>(rutasPorRol.entrySet());
        rutasOrdenadas.sort((a, b) -> {
            boolean aWildcard = a.getKey().endsWith("/**");
            boolean bWildcard = b.getKey().endsWith("/**");
            if (aWildcard != bWildcard) {
                return aWildcard ? 1 : -1;
            }
            return Integer.compare(b.getKey().length(), a.getKey().length());
        });

        http.authorizeHttpRequests(request -> {
            for (String rutaPublica : rutasPublicas) {
                request.requestMatchers(rutaPublica).permitAll();
            }
            for (var entrada : rutasOrdenadas) {
                String[] roles = entrada.getValue().toArray(String[]::new);
                request.requestMatchers(entrada.getKey()).hasAnyRole(roles);
            }
            request.anyRequest().authenticated();
        });

        XorCsrfTokenRequestAttributeHandler csrfHandler = new XorCsrfTokenRequestAttributeHandler();
        // Fuerza la carga del token CSRF antes de renderizar la vista (evita crear sesión después de vaciar el buffer)
        csrfHandler.setCsrfRequestAttributeName(null);

        http.csrf(csrf -> csrf
                .csrfTokenRequestHandler(csrfHandler)
        ).formLogin(form -> form // Configuración de formulario de login
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(logout -> logout // Configuración de logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exceptions -> exceptions // Manejo de excepciones
                .accessDeniedPage("/acceso_denegado")
        ).sessionManagement(session -> session // Configuración de sesiones
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );

        return http.build();
    }

    // Método para claves encriptadas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Autowired
    public void configurerGlobal(AuthenticationManagerBuilder build,
            @Lazy PasswordEncoder passwordEncoder,
            @Lazy UserDetailsService userDetailsService) throws Exception {
        build.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }
}
