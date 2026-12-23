package pe.edu.utp.condominio.api.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;
import pe.edu.utp.condominio.api.dominios.seguridad.security.FiltroJwt;

@Configuration
@EnableWebSecurity
public class SeguridadWebConfig {

    private final FiltroJwt filtroJwt;

    @Value("${CORS_ALLOWED_ORIGINS:}")
    private String corsAllowedOrigins;

    public SeguridadWebConfig(FiltroJwt filtroJwt) {
        this.filtroJwt = filtroJwt;
    }

    @Bean
    public SecurityFilterChain cadenaFiltrosSeguridad(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(configuracionCors()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autenticacion -> autenticacion
                        // 1. Autenticación pública, healthcheck y handshake HTTP inicial de WebSocket/SockJS
                        .requestMatchers("/auth/**", "/api/auth/**", "/api/health", "/api/ws/**", "/error")
                        .permitAll()

                        // 2. Perfil y autovinculación de usuarios
                        .requestMatchers(HttpMethod.GET, "/api/usuarios/me")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE", "CONSERJERIA")
                        .requestMatchers(HttpMethod.PUT, "/api/usuarios/me/vincular")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")
                        .requestMatchers(HttpMethod.PUT, "/api/usuarios/me/vincular-conserje")
                        .hasAnyRole("ADMINISTRADOR", "CONSERJERIA")

                        // 3. Condominios: solo lectura para residentes/propietarios/conserjería; CRUD solo ADMINISTRADOR
                        .requestMatchers(HttpMethod.GET, "/api/condominios/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE", "CONSERJERIA")

                        // 4. Unidades: gestión de ocupantes y CRUD solo ADMINISTRADOR; lectura y búsqueda de filtros permitidas
                        .requestMatchers("/api/unidades/*/ocupantes")
                        .hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/api/unidades/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE", "CONSERJERIA")
                        .requestMatchers(HttpMethod.POST, "/api/unidades/busqueda/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE", "CONSERJERIA")

                        // 5. Áreas comunes: reservas habilitadas para residentes/propietarios; catálogo CRUD solo ADMINISTRADOR
                        .requestMatchers("/api/areas-comunes/reservas/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")
                        .requestMatchers(HttpMethod.GET, "/api/areas-comunes/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")

                        // 6. Comunicados: solo lectura para residentes/propietarios; creación e IA solo ADMINISTRADOR
                        .requestMatchers(HttpMethod.GET, "/api/comunicados/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")

                        // 7. Asambleas: lectura y votación para residentes/propietarios; crear/terminar solo ADMINISTRADOR
                        .requestMatchers(HttpMethod.GET, "/api/asambleas/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")
                        .requestMatchers(HttpMethod.POST, "/api/asambleas/votos")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")

                        // 8. Calificaciones de áreas comunes
                        .requestMatchers(HttpMethod.GET, "/api/calificaciones/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")
                        .requestMatchers(HttpMethod.POST,
                                "/api/calificaciones/registrar",
                                "/api/calificaciones/area/*/actualizar-estado")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")

                        // 9. Incidencias: lectura y reporte para residentes/propietarios; cambio de estado solo ADMINISTRADOR
                        .requestMatchers(HttpMethod.GET, "/api/incidencias/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")
                        .requestMatchers(HttpMethod.POST, "/api/incidencias/area", "/api/incidencias/unidad")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")

                        // 10. Salud ambiental: consulta por área para residentes/propietarios; registros/evaluaciones solo ADMINISTRADOR
                        .requestMatchers(HttpMethod.GET,
                                "/api/salud-ambiental/checklists/area/**",
                                "/api/salud-ambiental/mantenimientos/area/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")

                        // 11. Finanzas: estados de cuenta propios/desgloses y registro de pagos para residentes/propietarios
                        .requestMatchers(HttpMethod.GET,
                                "/api/finanzas/estados-cuenta/mis-estados",
                                "/api/finanzas/estados-cuenta/*/desglose",
                                "/api/finanzas/estados-cuenta/*/pagos",
                                "/api/finanzas/pagos/unidad/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")
                        .requestMatchers(HttpMethod.POST, "/api/finanzas/pagos")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE")

                        // 12. Visitas: consulta y pre-registro general; ingreso/salida física solo ADMINISTRADOR y CONSERJERIA
                        .requestMatchers(HttpMethod.GET, "/api/visitas/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE", "CONSERJERIA")
                        .requestMatchers(HttpMethod.POST, "/api/visitas")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE", "CONSERJERIA")
                        .requestMatchers(HttpMethod.POST, "/api/visitas/ingreso", "/api/visitas/salida")
                        .hasAnyRole("ADMINISTRADOR", "CONSERJERIA")

                        // 13. Paquetería: consulta general; recepción y entrega en portería solo ADMINISTRADOR y CONSERJERIA
                        .requestMatchers(HttpMethod.GET, "/api/paqueteria/**")
                        .hasAnyRole("ADMINISTRADOR", "PROPIETARIO", "RESIDENTE", "CONSERJERIA")
                        .requestMatchers(HttpMethod.POST, "/api/paqueteria")
                        .hasAnyRole("ADMINISTRADOR", "CONSERJERIA")
                        .requestMatchers(HttpMethod.PUT, "/api/paqueteria/*/entrega")
                        .hasAnyRole("ADMINISTRADOR", "CONSERJERIA")

                        // 14. Resto de operaciones administrativas (CRUD admin, gastos, aprobación pagos, mantenimiento, historial, reportes)
                        .anyRequest().hasRole("ADMINISTRADOR"))
                .exceptionHandling(excepcion -> excepcion
                        .authenticationEntryPoint((solicitud, respuesta, excepcionAutenticacion) -> {
                            respuesta.setContentType("application/json");
                            respuesta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            respuesta.getWriter().write("{\"error\": \"No autorizado\"}");
                        })
                        .accessDeniedHandler((solicitud, respuesta, excepcionAccesoDenegado) -> {
                            respuesta.setContentType("application/json");
                            respuesta.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            respuesta.getWriter().write("{\"error\": \"Acceso denegado\"}");
                        }))
                .addFilterBefore(filtroJwt, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder codificadorContrasena() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager gestorAutenticacion(AuthenticationConfiguration configuracion) throws Exception {
        return configuracion.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource configuracionCors() {
        CorsConfiguration configuracion = new CorsConfiguration();
        List<String> origenesPermitidos = new ArrayList<>(
                Arrays.asList("http://localhost:4200", "https://*.vercel.app"));
        if (corsAllowedOrigins != null && !corsAllowedOrigins.isBlank()) {
            Arrays.stream(corsAllowedOrigins.split(","))
                    .map(String::trim)
                    .filter(origen -> !origen.isBlank())
                    .forEach(origenesPermitidos::add);
        }
        configuracion.setAllowedOriginPatterns(origenesPermitidos);
        configuracion.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        configuracion.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource origen = new UrlBasedCorsConfigurationSource();
        origen.registerCorsConfiguration("/**", configuracion);
        return origen;
    }
}
