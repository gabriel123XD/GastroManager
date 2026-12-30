
package pl.gastromanager.menu;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pl.gastromanager.menu.RestaurantSettingsRepository.Ustawienia;

@RestController
@RequestMapping("/api/restaurant")
public class RestaurantPublicController {

    private final RestaurantSettingsRepository repository;

    public RestaurantPublicController(
            RestaurantSettingsRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Ustawienia pobierzDaneRestauracji() {

        Ustawienia dane = repository.pobierzUstawienia();

        if (dane == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Brak danych restauracji."
            );
        }

        return dane;
    }
}
