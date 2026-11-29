package pl.vistula.crud;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService service;
    public CustomerController(CustomerService service) { this.service = service; }

    @GetMapping
    public List<Customer> findAll(@RequestParam(required = false) String name) { return service.findAll(name); }

    @GetMapping("/{id}")
    public Customer findById(@PathVariable long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest request) {
        Customer customer = service.create(request);
        return ResponseEntity.created(URI.create("/api/customers/" + customer.getId())).body(customer);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable long id, @Valid @RequestBody CustomerRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
