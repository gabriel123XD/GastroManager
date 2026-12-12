package pl.gastromanager.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import pl.gastromanager.auth.enums.EmployeeRole;

public class Employee {

    private final int id;
    private final String imie;
    private final String nazwisko;
    private final String email;
    private final String passwordHash;
    private final EmployeeRole rola;

    public Employee(
            int id,
            String imie,
            String nazwisko,
            String email,
            String passwordHash,
            EmployeeRole rola) {

        this.id = id;
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.email = email;
        this.passwordHash = passwordHash;
        this.rola = rola;
    }

    public int getId() {
        return id;
    }

    public String getImie() {
        return imie;
    }

    public String getNazwisko() {
        return nazwisko;
    }

    public String getEmail() {
        return email;
    }

    public EmployeeRole getRola() {
        return rola;
    }

    @JsonIgnore
    public String getPasswordHash() {
        return passwordHash;
    }

    @Override
    public String toString() {
        return "Uzytkownik: " + id +
               ", " + imie +
               " " + nazwisko +
               ", email: " + email +
               ", rola: " + rola;
    }
}
