package ci.inptic.flottetaxis.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/images/**", "/js/**", "/login").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(
            PasswordEncoder encoder,
            @Value("${app.security.demo.gestionnaire.username:gestionnaire}") String gestionnaireNom,
            @Value("${app.security.demo.gestionnaire.password:gestionnaire123}") String gestionnaireMotDePasse,
            @Value("${app.security.demo.chauffeur.username:chauffeur}") String chauffeurNom,
            @Value("${app.security.demo.chauffeur.password:chauffeur123}") String chauffeurMotDePasse,
            @Value("${app.security.demo.mecanicien.username:mecanicien}") String mecanicienNom,
            @Value("${app.security.demo.mecanicien.password:mecanicien123}") String mecanicienMotDePasse) {
        var gestionnaire = User.withUsername(gestionnaireNom)
                .password(encoder.encode(gestionnaireMotDePasse))
                .roles("GESTIONNAIRE")
                .build();
        var chauffeur = User.withUsername(chauffeurNom)
                .password(encoder.encode(chauffeurMotDePasse))
                .roles("CHAUFFEUR")
                .build();
        var mecanicien = User.withUsername(mecanicienNom)
                .password(encoder.encode(mecanicienMotDePasse))
                .roles("MECANICIEN")
                .build();
        return new InMemoryUserDetailsManager(gestionnaire, chauffeur, mecanicien);
    }
}
