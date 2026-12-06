
package pl.gastromanager.auth.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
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

    // DANE DO ZMIANY ROLI
    public record ZmianaRoliRequest(
            EmployeeRole rola
    ) {}

    // LISTA WSZYSTKICH UZYTKOWNIKOW
    // GET /api/admin/users
    @GetMapping
    public List<String[]> pobierzUzytkownikow() {

        return repository.pobierzListeUzytkownikow();
    }

    // ZMIANA ROLI UZYTKOWNIKA
    // PATCH /api/admin/users/{id}/rola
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
}
