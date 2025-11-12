package nl.jensvanrozendaal.sharedlistsapimvp.controller.test;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@Validated
public class TestController {
    @GetMapping
    public ResponseEntity<String> test() {
        System.out.println("Test called");
        return ResponseEntity.ok("Test");
    }
}