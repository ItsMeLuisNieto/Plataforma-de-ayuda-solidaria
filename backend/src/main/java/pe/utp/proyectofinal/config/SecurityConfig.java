package pe.utp.proyectofinal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean 
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    } // Define un bean de codificador de contraseñas utilizando BCryptPasswordEncoder

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Desactiva la protección CSRF para las rutas que comienzan con "/api/" y la ruta "/login/google"
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/login/google")) 
                .cors(Customizer.withDefaults())// Habilita la configuración predeterminada de CORS
                .authorizeHttpRequests(auth -> auth // Configura la autorización de solicitudes HTTP
                        // Rutas públicas de Swagger UI 
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml")
                        .permitAll()
                        // Autenticación REST y registro público
                        .requestMatchers("/api/auth/**", "/login/google", "/registrar", "/csrf").permitAll()
                        // Endpoints públicos de consulta (GET)
                        .requestMatchers(HttpMethod.GET, "/api/campanas/**", "/api/testimonios/**",
                                "/api/donaciones/**", "/api/donaciones-monetarias/**", "/api/reportes/**")
                        .permitAll()
                        // Registrar un yapeo requiere sesión; verificar/rechazar es acción ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/donaciones-monetarias").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/donaciones-monetarias/*/verificar",
                                "/api/donaciones-monetarias/*/rechazar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/donaciones-monetarias/**").hasRole("ADMIN")
                        // Endpoints protegidos por rol ADMIN
                        .requestMatchers("/api/recepcion-donaciones/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/campanas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/campanas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/campanas/**").hasRole("ADMIN")
                        // Vistas y acciones web que requieren autenticación
                        .requestMatchers("/donar-ahora", "/ver-voluntario", "/donar-bienes",
                                "/eventos", "/ver-campanas")
                        .authenticated()
                        .requestMatchers(HttpMethod.POST, "/campanas/**").authenticated()
                        .anyRequest().permitAll())
                .httpBasic(Customizer.withDefaults())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("pass")
                        .defaultSuccessUrl("/donar-ahora", true)
                        .failureUrl("/login?error=incorrect_credentials")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/kallpa-solidary")
                        .permitAll());

        return http.build(); // Construye y devuelve la cadena de filtros de seguridad configurada
    }
}
