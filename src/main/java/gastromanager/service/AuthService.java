package main.java.gastromanager.service;

import java.sql.SQLException;

import main.java.gastromanager.repository.EmployeeRepository;
import main.java.gastromanager.util.PasswordUtils;
import main.java.gastromanager.enums.EmployeeRole;

import main.java.gastromanager.model.Employee;

public class AuthService {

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
    

public String zarejestrujPracownika(
        String imie,
        String nazwisko,
        String email,
        String haslo,
        String powtorzHaslo) throws SQLException {

    String blad = sprawdzRejestracje(
            imie, nazwisko, email, haslo, powtorzHaslo
    );

    if (blad != null) {
        return blad;
    }

    EmployeeRepository repository = new EmployeeRepository();

    if (repository.czyEmailIstnieje(email)) {
        return "Użytkownik z podanym adresem e-mail już istnieje!";
    }

    String hashHasla = PasswordUtils.hashPassword(haslo);

    EmployeeRole rola = EmployeeRole.CUSTOMER;

    repository.dodajPracownika(
            imie,
            nazwisko,
            email,
            hashHasla,
            rola
    );

    return null;
}


public Employee zalogujPracownika(
        String email,
        String haslo) throws SQLException {

    if (email == null || haslo == null ||
            email.isBlank() || haslo.isEmpty()) {
        return null;
    }

    EmployeeRepository repository = new EmployeeRepository();

    Employee pracownik = repository.znajdzPoEmail(email);

    if (pracownik == null) {
        return null;
    }

    boolean poprawneHaslo = PasswordUtils.verifyPassword(
            haslo,
            pracownik.getPasswordHash()
    );

    if (!poprawneHaslo) {
        return null;
    }

    return pracownik;
}

}
