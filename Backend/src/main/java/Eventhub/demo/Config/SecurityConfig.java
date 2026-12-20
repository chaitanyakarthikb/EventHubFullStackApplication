package Eventhub.demo.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    private final JWTAuthenticationFilter jwtAuthenticationFilter;
    public SecurityConfig(JWTAuthenticationFilter jwtAuthenticationFilter){
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/user/signup","/api/v1/user/login").permitAll()
                        .requestMatchers(HttpMethod.GET,"/api/v1/venues/**","/api/v1/events/**")
                        .hasAnyRole("USER","ADMIN")
                        .requestMatchers(HttpMethod.POST,"/api/v1/venues/**","/api/v1/events/**").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,"/api/v1/venues/**","/api/v1/events/**").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,"/api/v1/venues/**","/api/v1/events/**").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,"/api/v1/registrations/event/**").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,"/api/v1/registrations/register/**").hasAnyRole("USER")
                        .requestMatchers(HttpMethod.POST,"/api/v1/registrations/cancel/**").hasAnyRole("USER")
                        .requestMatchers(HttpMethod.GET,"/api/v1/registrations/myregistrations/**").hasAnyRole("USER")
                        .anyRequest().denyAll()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
