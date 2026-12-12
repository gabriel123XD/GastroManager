
package pl.gastromanager.menu;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private final MenuRepository repository;

    public MenuController(MenuRepository repository) {
        this.repository = repository;
    }

    // DANE DO DODAWANIA PRODUKTU
    public record DodajProduktRequest(
            String nazwa,
            String opis,
            BigDecimal cena,
            String kategoria
    ) {}

    // DANE DO ZMIANY DOSTEPNOSCI
    public record DostepnoscRequest(
            Boolean dostepny
    ) {}

    // ODPOWIEDZ SERWERA
    public record MessageResponse(
            String komunikat
    ) {}

    // 1. POBIERANIE MENU
    // GET /api/menu
    @GetMapping
    public List<MenuItem> pobierzMenu(
            @RequestParam(required = false)
            String kategoria,

            @RequestParam(required = false)
            Boolean dostepne) {

        return repository.pobierzProdukty()
            .stream()

            .filter(produkt ->
                kategoria == null ||
                kategoria.equalsIgnoreCase(
                    produkt.kategoria()
                )
            )

            .filter(produkt ->
                dostepne == null ||
                produkt.dostepny() == dostepne
            )

            .toList();
    }

    // 2. DODAWANIE PRODUKTU
    // POST /api/menu
    // DOSTEP: ADMIN
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse dodajProdukt(
            @RequestBody DodajProduktRequest request) {

        // Walidacja danych
        if (request.nazwa() == null ||
                request.nazwa().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nazwa produktu nie moze byc pusta."
            );
        }

        if (request.cena() == null ||
                request.cena().compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cena musi byc wieksza od zera."
            );
        }

        if (request.kategoria() == null ||
                request.kategoria().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Kategoria nie moze byc pusta."
            );
        }

        // Zapis do Oracle przez repozytorium
        repository.dodajProdukt(
            request.nazwa().trim(),
            request.opis() == null
                ? ""
                : request.opis().trim(),
            request.cena(),
            request.kategoria().trim()
        );

        return new MessageResponse(
            "Produkt zostal dodany pomyslnie."
        );
    }

    // 3. ZMIANA DOSTEPNOSCI PRODUKTU
    // PATCH /api/menu/{id}/dostepnosc
    // DOSTEP: ADMIN
    @PatchMapping("/{id}/dostepnosc")
    public MessageResponse zmienDostepnosc(
            @PathVariable int id,
            @RequestBody DostepnoscRequest request) {

        if (id <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nieprawidlowe ID produktu."
            );
        }

        if (request.dostepny() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Podaj dostepnosc produktu."
            );
        }

        boolean zmieniono = repository.zmienDostepnosc(
            id,
            request.dostepny()
        );

        if (!zmieniono) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Nie znaleziono produktu."
            );
        }

        return new MessageResponse(
            "Dostepnosc produktu zostala zmieniona."
        );
    }
}
