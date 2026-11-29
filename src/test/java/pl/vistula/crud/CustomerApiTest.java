package pl.vistula.crud;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:apitest;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class CustomerApiTest {
    @Autowired MockMvc mvc;
    @Autowired CustomerRepository repository;
    @Autowired ObjectMapper json;
    private static final String JOHN = """
        {"firstName":"John","lastName":"Smith","email":"john@example.com"}
        """;

    @BeforeEach void resetDatabase() { repository.deleteAll(); }

    @Test void completeCrudLifecycle() throws Exception {
        String body = mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(JOHN))
            .andExpect(status().isCreated()).andExpect(header().string("Location", matchesPattern("/api/customers/[0-9]+")))
            .andExpect(jsonPath("$.id").isNumber()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();
        mvc.perform(get("/api/customers")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/customers/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("John"));
        mvc.perform(put("/api/customers/{id}", id).contentType(MediaType.APPLICATION_JSON).content(JOHN.replace("John", "Jane")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id)).andExpect(jsonPath("$.firstName").value("Jane"));
        mvc.perform(get("/api/customers/{id}", id)).andExpect(jsonPath("$.firstName").value("Jane"));
        mvc.perform(delete("/api/customers/{id}", id)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get("/api/customers/{id}", id)).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
        mvc.perform(get("/api/customers")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test void filtersBothNamesIgnoringCaseAndWhitespace() throws Exception {
        repository.save(new Customer(new CustomerRequest("John", "Smith", "john@example.com")));
        repository.save(new Customer(new CustomerRequest("Alice", "Jones", "alice@example.com")));
        mvc.perform(get("/api/customers").param("name", " oH ")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].firstName").value("John"));
        mvc.perform(get("/api/customers").param("name", "JONES")).andExpect(jsonPath("$[0].firstName").value("Alice"));
        mvc.perform(get("/api/customers").param("name", "absent")).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/customers").param("name", " ")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test void rejectsInvalidCustomerWithoutSaving() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
            .content("{\"firstName\":\" \",\"lastName\":\"Smith\",\"email\":\"invalid\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.firstName").exists()).andExpect(jsonPath("$.errors.email").exists());
        mvc.perform(get("/api/customers")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test void rejectsMalformedJsonAndInvalidId() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("{"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/customers/abc")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(JOHN.replace("{", "{\"id\":1,")))
            .andExpect(status().isBadRequest());
    }

    @Test void missingCustomerReturns404ForAllOperations() throws Exception {
        mvc.perform(get("/api/customers/999999")).andExpect(status().isNotFound());
        mvc.perform(put("/api/customers/999999").contentType(MediaType.APPLICATION_JSON).content(JOHN)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/customers/999999")).andExpect(status().isNotFound());
    }

    @Test void invalidUpdateLeavesCustomerUnchanged() throws Exception {
        Customer customer = repository.save(new Customer(new CustomerRequest("John", "Smith", "john@example.com")));
        mvc.perform(put("/api/customers/{id}", customer.getId()).contentType(MediaType.APPLICATION_JSON).content(JOHN.replace("john@example.com", "bad")))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/customers/{id}", customer.getId())).andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test void infoIsAvailableWithoutAuthentication() throws Exception {
        mvc.perform(get("/api/info")).andExpect(status().isOk())
            .andExpect(jsonPath("$.studentId").value("73476"))
            .andExpect(jsonPath("$.applicationName").value("First Java CRUD REST"))
            .andExpect(jsonPath("$.version").value("1.0.0"));
    }
}
