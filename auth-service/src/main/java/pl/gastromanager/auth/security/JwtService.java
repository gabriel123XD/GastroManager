package pl.gastromanager.auth.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import pl.gastromanager.auth.model.Employee;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    // WCZYTUJEMY TAJNY KLUCZ ZE ZMIENNEJ SRODOWISKOWEJ
    public JwtService(
            @Value("${GASTRO_JWT_SECRET}") String secret) {

        byte[] keyBytes = Base64.getDecoder().decode(
                secret.trim()
        );

        // HS256 wymaga odpowiednio mocnego klucza
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                "Klucz JWT musi miec minimum 32 bajty!"
            );
        }

        SecretKey key = new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );

        this.jwtEncoder = new NimbusJwtEncoder(
                new ImmutableSecret<>(key)
        );
    }

    // GENEROWANIE TOKENU PO POPRAWNYM LOGOWANIU
    public String wygenerujToken(Employee pracownik) {

        Instant teraz = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer("gastromanager-auth")

                // ID zalogowanego uzytkownika
                .subject(
                    String.valueOf(pracownik.getId())
                )

                // Rola uzytkownika
                .claim(
                    "rola",
                    pracownik.getRola().name()
                )

                // Data utworzenia tokenu
                .issuedAt(teraz)

                // Token wazny przez 60 minut
                .expiresAt(
                    teraz.plus(Duration.ofHours(1))
                )

                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(
                    header,
                    claims
                )
        ).getTokenValue();
    }
}
