package com.dollop.smartschoolbharat.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.dollop.smartschoolbharat.filter.SecurityFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private SecurityFilter securityFilter;

    @Autowired
    private InvalidUserAuthenticationPoint authenticationEntryPoint;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain configureAuth(HttpSecurity http) throws Exception {

        // ✅ CORS
        http.cors(cors -> cors.configurationSource(request -> {
            var config = new org.springframework.web.cors.CorsConfiguration();

            config.setAllowedOrigins(List.of("http://localhost:4200"));
            config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
            config.setAllowedHeaders(List.of("*"));
            config.setAllowCredentials(true);

            return config;
        }));

        http.csrf(csrf -> csrf.disable());

        http.authorizeHttpRequests(auth -> auth

            // ✅ Preflight
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

            // ✅ Public APIs
            .requestMatchers(
                    "/api/auth/**",
                    "/api/language/**",
                    "/api/address/**",
                    "/api/otp/**",
                    "/api/announcement/get-announcements"
            ).permitAll()

            
            .requestMatchers("/api/schools/stats/**").permitAll()
            .requestMatchers("/api/students/stats/**").permitAll()
            
            // ================= SUPER ADMIN =================
            .requestMatchers("/api/state-admins/**").hasRole("SUPER_ADMIN")
            .requestMatchers(HttpMethod.POST, "/api/states/**").hasRole("SUPER_ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/states/**").hasRole("SUPER_ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/states/count").permitAll()
          
            .requestMatchers("/api/students", "/api/students/**")
            .hasAnyRole("SCHOOL_ADMIN", "SUPER_ADMIN")
            // ================= SCHOOLS (🔥 FIXED) =================
            .requestMatchers("/api/schools", "/api/schools/**")
            .hasAnyRole("SUPER_ADMIN", "DISTRICT_ADMIN", "SCHOOL_ADMIN")

            // ================= SCHOOL ADMIN =================
            .requestMatchers("/api/sections/**").hasRole("SCHOOL_ADMIN")
            .requestMatchers("/api/exams/**").hasRole("SCHOOL_ADMIN")
            .requestMatchers("/api/marks/**").hasRole("SCHOOL_ADMIN")
            .requestMatchers("/api/notices/**").hasRole("SCHOOL_ADMIN")
            .requestMatchers("/api/master-data/**")
            .hasAnyRole("SCHOOL_ADMIN", "SUPER_ADMIN")
            
            .requestMatchers("/api/admin/dashboard/**")
            .hasAnyRole("SCHOOL_ADMIN")
            // ================= STAFF =================
            .requestMatchers("/api/staff/**").hasAnyRole("SCHOOL_ADMIN", "SUPER_ADMIN")

            // ================= TEACHER =================
            .requestMatchers(HttpMethod.POST, "/api/attendance/**").hasRole("TEACHER")
            .requestMatchers(HttpMethod.PUT, "/api/attendance/**").hasRole("TEACHER")
            .requestMatchers(HttpMethod.DELETE, "/api/attendance/**").hasRole("TEACHER")

            .requestMatchers(HttpMethod.GET, "/api/attendance/**")
            .hasAnyRole("TEACHER", "SCHOOL_ADMIN")

            .requestMatchers("/api/attendance/monthly/**")
            .hasAnyRole("TEACHER", "SCHOOL_ADMIN")

            // ================= HOMEWORK =================
            .requestMatchers("/api/homework/all")
            .hasAnyRole("TEACHER","PARENT","SCHOOL_ADMIN")
            
            .requestMatchers("/api/homework/teacher/**")
            .hasRole("TEACHER")
            .requestMatchers("/api/homework/**")
            .hasAnyRole("TEACHER", "PARENT", "SCHOOL_ADMIN")

            // ================= PARENT =================
            .requestMatchers("/api/parent/**").hasAnyRole("PARENT", "SCHOOL_ADMIN")
            // ================= TEACHER CLASS =================
            .requestMatchers(HttpMethod.POST, "/api/teacher-classes/**").hasRole("SCHOOL_ADMIN")
            .requestMatchers(HttpMethod.DELETE, "/api/teacher-classes/**").hasRole("SCHOOL_ADMIN")
            .requestMatchers(HttpMethod.GET, "/api/teacher-classes/**")
            .hasAnyRole("SCHOOL_ADMIN", "SUPER_ADMIN")

            // ================= TEACHERS =================
            .requestMatchers("/api/teachers/**")
            .hasAnyRole("SUPER_ADMIN", "SCHOOL_ADMIN")
            
            .requestMatchers("/api/master-data/**")
            .hasAnyRole("SCHOOL_ADMIN", "SUPER_ADMIN")
            
            .requestMatchers("/api/student-classes/**")
            .hasAnyRole("SCHOOL_ADMIN", "TEACHER")

         // ✅ ADD HERE 👇

         // ================= PLAN =================
         .requestMatchers("/api/plan/**")
         .hasAnyRole("SUPER_ADMIN", "DISTRICT_ADMIN")

         // ================= SUBSCRIPTION =================
         .requestMatchers("/api/subscription/**")
         .hasAnyRole("SUPER_ADMIN", "DISTRICT_ADMIN")

         // ================= REVENUE =================
         .requestMatchers("/api/revenue/**")
         .hasAnyRole("SUPER_ADMIN", "DISTRICT_ADMIN")

            // ================= बाकी =================
            .anyRequest().authenticated()
        );

        // ❗ Exception + Stateless
        http.exceptionHandling(ex -> ex.authenticationEntryPoint(authenticationEntryPoint))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // 🔐 JWT filter
        http.authenticationProvider(daoAuthenticationProvider());
        http.addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}