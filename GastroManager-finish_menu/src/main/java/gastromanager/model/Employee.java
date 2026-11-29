package main.java.gastromanager.model;
import main.java.gastromanager.enums.EmployeeRole;

public class Employee {
	private int id;
    private String imie;
    private String nazwisko;
    private String email;
    private String haslo;
    private EmployeeRole rola;
    
    public Employee(int id, String imie,String nazwisko, String email,String haslo, EmployeeRole rola) {
		this.id = id;
		this.imie = imie;
		this.nazwisko = nazwisko;
		this.email = email;
		this.haslo = haslo;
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
    
    @Override
    public String toString() {
        return "Informacje o pracowniku:\n" +
               "ID: " + id + ", " +
               "Imię: " + imie + ", " +
               "Nazwisko: " + nazwisko + ", " +
               "Email: " + email + ", " +
               "Rola: " + rola;
    }

    public void wypiszInformacje() {
        System.out.println(this.toString());
    }
    

	public String getPasswordHash() {
	    return haslo;
	}

    
}
