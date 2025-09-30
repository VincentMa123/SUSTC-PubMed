package io.pubmed.config;

import org.springframework.boot.autoconfigure.security.reactive.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationProvider customAuthenticationProvider() {
        return new CustomAuthenticationProvider();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .sessionManagement()
                    .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .and()
                .authorizeRequests()
                    .antMatchers("/login", "/register").permitAll()
                    .antMatchers("/").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/grants/funded-papers").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/articles/citations").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/keywords/article-count").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/articles/citations").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/articles/add").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/authors/articles-citations").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/authors/most-articles-journal").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/authors/link-authors").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/journal/impact-factor").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/journal/update-name").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .antMatchers("/api/articles/add-and-update-if").hasAnyRole("USER", "EDITOR", "ADMIN")
                    .anyRequest().authenticated()
                .and()
                .formLogin() // Enables form-based login
                    .loginPage("/login")
                    .defaultSuccessUrl("/", true)
                    .permitAll()
                .and()
                .logout()
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login")
                    .invalidateHttpSession(true)
                    .clearAuthentication(true)
                    .permitAll()
                .and()
                .csrf().disable();
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); // No password encoding (not recommended for production)
    }
}

