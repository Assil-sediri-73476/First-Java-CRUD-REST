package pl.vistula.crud;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) { this.repository = repository; }

    public List<Customer> findAll(String name) {
        if (name == null || name.isBlank()) return repository.findAll(Sort.by("id"));
        String term = name.trim();
        return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrderByIdAsc(term, term);
    }

    public Customer findById(long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer " + id + " was not found"));
    }

    @Transactional
    public Customer create(CustomerRequest request) { return repository.save(new Customer(request)); }

    @Transactional
    public Customer update(long id, CustomerRequest request) {
        Customer customer = findById(id);
        customer.update(request);
        return repository.save(customer);
    }

    @Transactional
    public void delete(long id) { repository.delete(findById(id)); }
}
