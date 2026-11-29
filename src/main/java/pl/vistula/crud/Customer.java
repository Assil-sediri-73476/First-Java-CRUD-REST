package pl.vistula.crud;

import jakarta.persistence.*;

@Entity
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String firstName;
    @Column(nullable = false, length = 100)
    private String lastName;
    @Column(nullable = false, length = 254)
    private String email;

    protected Customer() { }

    public Customer(CustomerRequest request) { update(request); }

    public void update(CustomerRequest request) {
        firstName = request.firstName().trim();
        lastName = request.lastName().trim();
        email = request.email().trim();
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
}
