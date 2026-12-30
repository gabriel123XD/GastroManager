
package pl.gastromanager.order;

import org.springframework.web.bind.annotation.*;

import pl.gastromanager.order.SalesReportRepository.Raport;

@RestController
@RequestMapping("/api/admin/reports")
public class SalesReportController {

    private final SalesReportRepository repository;

    public SalesReportController(
            SalesReportRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/sales")
    public Raport pobierzRaportSprzedazy() {
        return repository.pobierzRaport();
    }
}
