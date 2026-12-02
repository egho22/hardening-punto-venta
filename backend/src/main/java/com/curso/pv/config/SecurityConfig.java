package com.curso.pv.config;

import com.curso.pv.security.CodificadorEnClaro;
import com.curso.pv.security.UsuariosDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    static final String ROL_ADMIN = "ROL_ADMIN";

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http,
                                                 HttpSessionSecurityContextRepository contextoRepositorio) throws Exception {
        http
                // VULNERABILIDAD: sin proteccion CSRF
                .csrf(csrf -> csrf.disable())
                .cors(cors -> { })
                // VULNERABILIDAD: sin CSP ni demas cabeceras de seguridad
                .headers(headers -> { })

                // VULNERABILIDAD: la sesion no se renueva al iniciar sesion (session fixation)
                .sessionManagement(sesion -> sesion
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .sessionFixation(fixacion -> { }))

                // VULNERABILIDAD: se reutiliza la sesion existente sin validar su origen
                .securityContext(contexto -> contexto.securityContextRepository(contextoRepositorio))

                // V-03 (corregida): denegacion por defecto y autorizacion por rol en el servidor.
                // El orden importa: gana la primera regla que coincide.
                .authorizeHttpRequests(auth -> auth
                        // Publico: solo autenticacion y salud
                        .requestMatchers(POST, "/api/auth/login", "/api/auth/registro", "/api/auth/logout").permitAll()
                        .requestMatchers(GET, "/api/auth/yo", "/api/salud").permitAll()
                        // Cambio de contrasena: cualquier usuario con sesion (el controlador
                        // verifica que sea la propia cuenta o que el usuario sea ADMIN)
                        .requestMatchers(POST, "/api/usuarios/*/password").authenticated()
                        // Administracion: solo ADMIN
                        .requestMatchers("/api/usuarios/**", "/api/configuracion/**", "/api/diagnostico",
                                "/api/integraciones/**", "/api/auth/sesion", "/api/auth/fijar-sesion",
                                "/actuator/**").hasAuthority(ROL_ADMIN)
                        .requestMatchers(GET, "/api/reportes/resumen").authenticated()
                        .requestMatchers("/api/reportes/**").hasAuthority(ROL_ADMIN)
                        .requestMatchers(GET, "/api/pagos", "/api/pagos/tarjeta", "/api/pagos/configuracion").hasAuthority(ROL_ADMIN)
                        .requestMatchers(POST, "/api/ventas/*/anular").hasAuthority(ROL_ADMIN)
                        .requestMatchers(GET, "/api/ventas/buscar", "/api/ventas/inventario/**").hasAuthority(ROL_ADMIN)
                        .requestMatchers(POST, "/api/productos/**", "/api/categorias/**").hasAuthority(ROL_ADMIN)
                        .requestMatchers(PUT, "/api/productos/**").hasAuthority(ROL_ADMIN)
                        .requestMatchers(DELETE, "/api/productos/**", "/api/categorias/**", "/api/clientes/**").hasAuthority(ROL_ADMIN)
                        // Todo lo demas exige sesion
                        .anyRequest().authenticated())
                // 401 sin sesion (sin el dialogo de HTTP Basic) y 403 sin permiso
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((peticion, respuesta, denegacion) ->
                                respuesta.sendError(HttpStatus.FORBIDDEN.value())))

                // VULNERABILIDAD: HTTP Basic habilitado, las credenciales viajan en cada peticion
                .httpBasic(basic -> { })
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable());

        return http.build();
    }

    @Bean
    public HttpSessionSecurityContextRepository contextoRepositorio() {
        // VULNERABILIDAD: la sesion se guarda tal cual en el contenedor, sin cifrar
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityContextRepository securityContextRepository(HttpSessionSecurityContextRepository repositorio) {
        return repositorio;
    }

    @Bean
    public DaoAuthenticationProvider proveedorDeAutenticacion(UsuariosDetailsService detailsService) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(detailsService);
        // VULNERABILIDAD: comparacion de contrasenas en texto plano
        proveedor.setPasswordEncoder(new CodificadorEnClaro());
        return proveedor;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}