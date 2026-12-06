
package pl.gastromanager.order;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository repository;

    public OrderController(OrderRepository repository) {
        this.repository = repository;
    }

    public record OrderRequest(
            Map<Integer, Integer> koszyk
    ) {}

    public record OrderResponse(
            int idZamowienia,
            String status
    ) {}

    public record MessageResponse(
            String komunikat
    ) {}

    // SKLADANIE ZAMOWIENIA
    @PostMapping
    public ResponseEntity<OrderResponse> zlozZamowienie(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody OrderRequest request) {

        int idKlienta = Integer.parseInt(
            jwt.getSubject()
        );

        int id = repository.zapiszZamowienie(
            idKlienta,
            request.koszyk()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(new OrderResponse(id, "NEW"));
    }

    // HISTORIA ZAMOWIEN ZALOGOWANEGO KLIENTA
    @GetMapping("/my")
    public List<String[]> mojeZamowienia(
            @AuthenticationPrincipal Jwt jwt) {

        int idKlienta = Integer.parseInt(
            jwt.getSubject()
        );

        return repository.pobierzZamowieniaKlienta(
            idKlienta
        );
    }

    // NIEPRAWIDLOWY KOSZYK
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<MessageResponse> niepoprawneDane(
            IllegalArgumentException e) {

        return ResponseEntity
            .badRequest()
            .body(new MessageResponse(e.getMessage()));
    }
}
