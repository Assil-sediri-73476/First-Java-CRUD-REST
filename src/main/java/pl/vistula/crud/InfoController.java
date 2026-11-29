package pl.vistula.crud;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
public class InfoController {
    private final Info info;
    public InfoController(@Value("${app.student-id}") String studentId,
                          @Value("${spring.application.name}") String name,
                          @Value("${app.version}") String version) {
        info = new Info(studentId, name, version);
    }

    @GetMapping("/api/info")
    public Info info() { return info; }

    public record Info(String studentId, String applicationName, String version) { }
}
