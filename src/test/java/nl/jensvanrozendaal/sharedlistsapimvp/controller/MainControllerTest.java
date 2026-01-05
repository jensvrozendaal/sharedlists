package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MainControllerTest {

    @Test
    void endpoints_return_expected_strings() {
        MainController c = new MainController();
        assertThat(c.allAcces()).isEqualTo("Everyone acces");
        assertThat(c.userAcces()).isEqualTo("User Acces with JWT");
        assertThat(c.adminAcces()).isEqualTo("Admin Acces with JWT");
    }
}

