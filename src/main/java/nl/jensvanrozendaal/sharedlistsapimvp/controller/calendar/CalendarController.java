package nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/calendar")
@Validated
public class CalendarController {
    @GetMapping
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("<h1>Calendar Controller</h1>");
    }
}
