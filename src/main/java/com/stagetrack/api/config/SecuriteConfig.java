package com.stagetrack.api.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

@Configuration
public class SecuriteConfig {

    private static final Logger log = LoggerFactory.getLogger(SecuriteConfig.class);
    private static final int TAILLE_MINIMALE = 32;

    @Bean
    SecurityFilterChain securite(HttpSecurity http) throws Exception {
        return http
                // pas de session ni de cookie : chaque requête porte son jeton, donc pas de risque CSRF
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/auth/**", "/api/offres", "/api/accueil").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())   // l'interface, la documentation et l'état de santé
                .headers(h -> h.contentSecurityPolicy(c -> c.policyDirectives(
                        "default-src 'self'; img-src 'self' data:; style-src 'self' 'unsafe-inline'; "
                                + "object-src 'none'; base-uri 'self'; frame-ancestors 'none'")))
                .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
                .build();
    }

    @Bean
    PasswordEncoder encodeurMotDePasse() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecretKey cleJwt(StagetrackProprietes proprietes) {
        String secret = proprietes.jwtSecret();
        byte[] octets;
        if (secret == null || secret.isBlank()) {
            log.warn("JWT_SECRET absent : clé aléatoire, il faudra se reconnecter après chaque démarrage");
            octets = new byte[TAILLE_MINIMALE];
            new SecureRandom().nextBytes(octets);
        } else {
            octets = secret.getBytes(StandardCharsets.UTF_8);
            if (octets.length < TAILLE_MINIMALE) {
                throw new IllegalStateException("JWT_SECRET doit faire au moins 32 caractères");
            }
        }
        return new SecretKeySpec(octets, "HmacSHA256");
    }

    @Bean
    JwtEncoder encodeurJwt(SecretKey cle) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(cle));
    }

    @Bean
    JwtDecoder decodeurJwt(SecretKey cle) {
        return NimbusJwtDecoder.withSecretKey(cle).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
