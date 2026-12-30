
package pl.gastromanager.menu;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pl.gastromanager.menu.RestaurantSettingsRepository.Ustawienia;

@RestController
@RequestMapping("/api/admin/settings")
public class RestaurantSettingsController {

    private final RestaurantSettingsRepository repository;

    public RestaurantSettingsController(
            RestaurantSettingsRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Ustawienia pobierzUstawienia() {

        Ustawienia dane = repository.pobierzUstawienia();

        if (dane == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Nie znaleziono ustawien restauracji."
            );
        }

        return dane;
    }

    @PutMapping
    public ResponseEntity<Void> zapiszUstawienia(
            @RequestBody Ustawienia dane) {

        if (dane == null
                || dane.nazwa() == null
                || dane.nazwa().isBlank()
                || dane.nazwa().trim().length() > 100
                || zaDlugi(dane.adres(), 255)
                || zaDlugi(dane.telefon(), 30)
                || zaDlugi(dane.opis(), 500)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nieprawidlowe dane restauracji."
            );
        }

        Ustawienia poprawne = new Ustawienia(
            dane.nazwa().trim(),
            oczysc(dane.adres()),
            oczysc(dane.telefon()),
            oczysc(dane.opis())
        );

        if (!repository.zapiszUstawienia(poprawne)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Nie znaleziono ustawien restauracji."
            );
        }

        return ResponseEntity.noContent().build();
    }

    private boolean zaDlugi(String tekst, int limit) {
        return tekst != null && tekst.trim().length() > limit;
    }

    private String oczysc(String tekst) {
        return tekst == null || tekst.isBlank()
                ? null : tekst.trim();
    }
}
