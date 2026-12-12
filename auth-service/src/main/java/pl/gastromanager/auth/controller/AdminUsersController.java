
package pl.gastromanager.auth.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pl.gastromanager.auth.enums.EmployeeRole;
import pl.gastromanager.auth.repository.EmployeeRepository;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUsersController {

    private final EmployeeRepository repository;

    public AdminUsersController(EmployeeRepository repository) {
        this.repository = repository;
    }

    public record ZmianaRoliRequest(EmployeeRole rola) {}

    // LISTA UZYTKOWNIKOW
    @GetMapping
    public List<String[]> pobierzUzytkownikow() {
        return repository.pobierzListeUzytkownikow();
    }

    // ZMIANA ROLI
    @PatchMapping("/{id}/rola")
    public boolean zmienRole(
            @PathVariable int id,
            @RequestBody ZmianaRoliRequest request) {

        if (id <= 0 || request.rola() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nieprawidlowe dane zmiany roli."
            );
        }

        return repository.zmienRoleUzytkownika(
            id,
            request.rola()
        );
    }

    // USUWANIE UZYTKOWNIKA - TYLKO ADMIN
    // DELETE /api/admin/users/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> usunUzytkownika(
            @PathVariable int id,
            @AuthenticationPrincipal Jwt jwt) {

        if (id <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nieprawidlowe ID uzytkownika."
            );
        }

        // Administrator nie moze usunac siebie
        if (String.valueOf(id).equals(jwt.getSubject())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Nie mozna usunac wlasnego konta."
            );
        }

        EmployeeRepository.WynikUsuwania wynik =
                repository.usunUzytkownika(id);

        return switch (wynik) {

            case USUNIETY ->
                ResponseEntity.noContent().build();

            case NIE_ISTNIEJE ->
                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Uzytkownik nie istnieje."
                );

            case ADMIN_CHRONIONY ->
                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Nie mozna usunac administratora."
                );

            case POWIAZANE_DANE ->
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Konto ma powiazane dane lub zamowienia."
                );
        };
    }
}
