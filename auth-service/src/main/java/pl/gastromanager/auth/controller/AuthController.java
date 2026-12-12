package pl.gastromanager.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import pl.gastromanager.auth.enums.EmployeeRole;
import pl.gastromanager.auth.model.Employee;
import pl.gastromanager.auth.service.AuthService;
import pl.gastromanager.auth.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(
            AuthService authService,
            JwtService jwtService) {

        this.authService = authService;
        this.jwtService = jwtService;
    }

    // DANE DO LOGOWANIA
    public record LoginRequest(
            String email,
            String haslo
    ) {}

    // DANE DO REJESTRACJI
    public record RegisterRequest(
            String imie,
            String nazwisko,
            String email,
            String haslo,
            String powtorzHaslo
    ) {}

    // ODPOWIEDZ LOGOWANIA
    public record UserResponse(
            int id,
            String imie,
            String nazwisko,
            String email,
            EmployeeRole rola,
            String token
    ) {}

    // INFORMACJE O ZALOGOWANYM UZYTKOWNIKU
    public record MeResponse(
            int id,
            String rola
    ) {}

    public record MessageResponse(
            String komunikat
    ) {}

    // LOGOWANIE
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request) {

        Employee user = authService.zalogujPracownika(
                request.email(),
                request.haslo()
        );

        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse(
                        "Nieprawidlowy e-mail lub haslo."
                    ));
        }

        // GENERUJEMY TOKEN JWT
        String token = jwtService.wygenerujToken(user);

        UserResponse odpowiedz = new UserResponse(
                user.getId(),
                user.getImie(),
                user.getNazwisko(),
                user.getEmail(),
                user.getRola(),
                token
        );

        return ResponseEntity.ok(odpowiedz);
    }

    // REJESTRACJA
    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(
            @RequestBody RegisterRequest request) {

        String blad = authService.zarejestrujPracownika(
                request.imie(),
                request.nazwisko(),
                request.email(),
                request.haslo(),
                request.powtorzHaslo()
        );

        if (blad != null) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(blad));
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new MessageResponse(
                    "Rejestracja zakonczona pomyslnie!"
                ));
    }

    // CHRONIONY ENDPOINT - WYMAGA TOKENU JWT
    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(
            @AuthenticationPrincipal Jwt jwt) {

        int id = Integer.parseInt(jwt.getSubject());

        String rola = jwt.getClaimAsString("rola");

        MeResponse odpowiedz = new MeResponse(
                id,
                rola
        );

        return ResponseEntity.ok(odpowiedz);
    }
}
