package pl.vistula.crud;

import jakarta.validation.constraints.*;

// Clients provide customer details; the database generates the ID.
public record CustomerRequest(
    @NotBlank @Size(max = 100) String firstName,
    @NotBlank @Size(max = 100) String lastName,
    @NotBlank @Email @Size(max = 254) String email
) { }
