package com.lostfound.campus.config;
import com.lostfound.campus.repository.PenggunaRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.http.HttpMethod;
import jakarta.servlet.DispatcherType;
import java.util.Locale;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }
    @Bean UserDetailsService users(PenggunaRepository repository) {
        return email -> repository.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT))
            .map(p -> User.withUsername(p.getEmail()).password(p.getPasswordHash())
                .roles(p.getRole().toUpperCase(Locale.ROOT))
                .disabled(!"aktif".equals(p.getStatusAkun())).build())
            .orElseThrow(() -> new UsernameNotFoundException("Akun tidak ditemukan."));
    }
    @Bean SecurityFilterChain filterChain(HttpSecurity http, PenggunaRepository users) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                .requestMatchers("/assets/**", "/login", "/register", "/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/", "/laporan/{id}", "/foto/{id}").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(login -> login.loginPage("/login").usernameParameter("email")
                .defaultSuccessUrl("/riwayat", false).failureUrl("/login?error").permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").deleteCookies("JSESSIONID"))
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'; img-src 'self' data:; style-src 'self'; script-src 'self'; object-src 'none'; base-uri 'self'; frame-ancestors 'none'; form-action 'self'"))
                .referrerPolicy(ref -> ref.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.SAME_ORIGIN)))
            .addFilterBefore(new AuthRateLimitFilter(), UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(new ActiveAccountFilter(users), AnonymousAuthenticationFilter.class);
        return http.build();
    }
}
