package pl.gastromanager.menu.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // ZASADY DOSTEPU DO MENU SERVICE
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtConverter)
            throws Exception {

        return http

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth
            		

                // WEWNETRZNA OBSLUGA BLEDOW
                .dispatcherTypeMatchers(
                    DispatcherType.ERROR,
                    DispatcherType.FORWARD
                ).permitAll()

                // ODCZYT MENU JEST PUBLICZNY
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/menu",
                    "/api/menu/**"
                ).permitAll()

                // ZMIANY MENU TYLKO DLA ADMINA
                .requestMatchers(
                    "/api/menu",
                    "/api/menu/**"
                ).hasRole("ADMIN")
                

                .requestMatchers("/api/admin/settings").hasRole("ADMIN")


				.requestMatchers(
				    HttpMethod.GET,
				    "/api/restaurant"
				).permitAll()

                
                // WSZYSTKO INNE ZABLOKOWANE
                .anyRequest().denyAll()
                
                
            )

            // WERYFIKACJA JWT
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                        jwtConverter
                    )
                )
            )

            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable())

            .build();
    }

    // WERYFIKACJA PODPISU TOKENU JWT
    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${GASTRO_JWT_SECRET}") String secret) {

        byte[] keyBytes = Base64
                .getDecoder()
                .decode(secret.trim());

        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                "Klucz JWT musi miec minimum 32 bajty!"
            );
        }

        SecretKey key = new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder.withSecretKey(key)
                    .macAlgorithm(MacAlgorithm.HS256)
                    .build();

        // Sprawdzamy wystawce i waznosc JWT
        decoder.setJwtValidator(
            JwtValidators.createDefaultWithIssuer(
                "gastromanager-auth"
            )
        );

        return decoder;
    }

    // ODCZYT ROLI Z TOKENU JWT
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter roleConverter =
                new JwtGrantedAuthoritiesConverter();

        // W tokenie mamy pole "rola", np. ADMIN
        roleConverter.setAuthoritiesClaimName("rola");

        // ADMIN zostanie rozpoznany jako ROLE_ADMIN
        roleConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
            roleConverter
        );

        return converter;
    }
}
