
package pl.gastromanager.order;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import pl.gastromanager.order.ChefOrderRepository.Zamowienie;

@RestController
@RequestMapping("/api/chef/orders")
public class ChefOrderController {

    private final ChefOrderRepository repository;

    public ChefOrderController(
            ChefOrderRepository repository) {
        this.repository = repository;
    }

    public record AkcjaRequest(String akcja) {}

    // LISTA ZAMOWIEN DLA KUCHNI
    @GetMapping
    public List<Zamowienie> listaZamowien() {
        return repository.pobierzZamowienia();
    }

    // PRZYJECIE / ROZPOCZECIE / ZAKONCZENIE
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> zmienStatus(
            @PathVariable int id,
            @RequestBody AkcjaRequest request) {

        if (id <= 0
                || request == null
                || request.akcja() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nieprawidlowa akcja."
            );
        }

        String poprzedni;
        String nowy;

        switch (request.akcja()
                .trim()
                .toUpperCase(Locale.ROOT)) {

            case "ACCEPT" -> {
                poprzedni = "NEW";
                nowy = "PENDING";
            }

            case "START" -> {
                poprzedni = "PENDING";
                nowy = "PREPARING";
            }

            case "READY" -> {
                poprzedni = "PREPARING";
                nowy = "READY";
            }

            default -> throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nieznana akcja kucharza."
            );
        }

        boolean zapisano = repository.zmienStatus(
            id, poprzedni, nowy
        );

        if (!zapisano) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Zamowienie ma juz inny status. Odswiez liste."
            );
        }

        return ResponseEntity.noContent().build();
    }
}
