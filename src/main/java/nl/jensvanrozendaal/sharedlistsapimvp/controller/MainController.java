package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class MainController {

    @GetMapping("/welcome")
    public String allAcces() {
        return "Everyone acces";
    }

    @GetMapping("/user")
    public String userAcces() {
        return "User Acces with JWT";
    }

    @GetMapping("/admin")
    public String adminAcces() {
        return "Admin Acces with JWT";
    }

}
