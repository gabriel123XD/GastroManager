package pl.gastromanager.auth.service;

import org.springframework.stereotype.Service;

import pl.gastromanager.auth.enums.EmployeeRole;
import pl.gastromanager.auth.model.Employee;
import pl.gastromanager.auth.repository.EmployeeRepository;
import pl.gastromanager.auth.util.PasswordUtils;

@Service
public class AuthService {

    private final EmployeeRepository repository;

    public AuthService(EmployeeRepository repository) {
        this.repository = repository;
    }

    // WALIDACJA DANYCH REJESTRACJI
    public String sprawdzRejestracje(
            String imie,
            String nazwisko,
            String email,
            String haslo,
            String powtorzHaslo) {

        if (imie == null || nazwisko == null ||
            email == null || haslo == null ||
            powtorzHaslo == null ||
            imie.isBlank() || nazwisko.isBlank() ||
            email.isBlank() || haslo.isEmpty() ||
            powtorzHaslo.isEmpty()) {

            return "Wypełnij wszystkie pola!";
        }

        if (!imie.trim().matches("[\\p{L} '-]{2,}") ||
            !nazwisko.trim().matches("[\\p{L} '-]{2,}")) {

            return "Niepoprawne imię lub nazwisko!";
        }

        if (!email.trim().matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            return "Niepoprawny adres e-mail!";
        }

        if (!haslo.matches(
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)"
                + "(?=.*[^A-Za-z0-9]).{8,}$")) {

            return "Hasło musi mieć minimum 8 znaków, "
                 + "małą i wielką literę, cyfrę "
                 + "oraz znak specjalny!";
        }

        if (!haslo.equals(powtorzHaslo)) {
            return "Podane hasła nie są identyczne!";
        }

        return null;
    }

    // REJESTRACJA NOWEGO UZYTKOWNIKA
    public String zarejestrujPracownika(
            String imie,
            String nazwisko,
            String email,
            String haslo,
            String powtorzHaslo) {

        String blad = sprawdzRejestracje(
                imie,
                nazwisko,
                email,
                haslo,
                powtorzHaslo
        );

        if (blad != null) {
            return blad;
        }

        if (repository.czyEmailIstnieje(email)) {
            return "Użytkownik z podanym adresem e-mail już istnieje!";
        }

        String hashHasla =
                PasswordUtils.hashPassword(haslo);

        // NOWY UZYTKOWNIK ZAWSZE OTRZYMUJE ROLE CUSTOMER
        repository.dodajPracownika(
                imie.trim(),
                nazwisko.trim(),
                email,
                hashHasla,
                EmployeeRole.CUSTOMER
        );

        return null;
    }

    // LOGOWANIE UZYTKOWNIKA
    public Employee zalogujPracownika(
            String email,
            String haslo) {

        if (email == null || haslo == null ||
            email.isBlank() || haslo.isEmpty()) {

            return null;
        }

        Employee pracownik =
                repository.znajdzPoEmail(email);

        if (pracownik == null) {
            return null;
        }

        boolean poprawneHaslo =
                PasswordUtils.verifyPassword(
                    haslo,
                    pracownik.getPasswordHash()
                );

        if (!poprawneHaslo) {
            return null;
        }

        return pracownik;
    }
}
