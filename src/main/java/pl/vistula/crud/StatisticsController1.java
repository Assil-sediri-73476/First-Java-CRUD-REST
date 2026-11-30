package pl.vistula.crud;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/customers/statistics -> number of customers (counted live from the database).
 *
 * @author Mohamed Ayad
 */
@RestController
public class StatisticsController {

    private final CustomerRepository repository;

    public StatisticsController(CustomerRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/customers/statistics")
    public Map<String, Object> statistics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalCustomers", repository.count());
        stats.put("contributorStudentId", "73180");
        return stats;
    }
}
