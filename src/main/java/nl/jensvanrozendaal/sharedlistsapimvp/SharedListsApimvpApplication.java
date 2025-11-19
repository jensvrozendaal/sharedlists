package nl.jensvanrozendaal.sharedlistsapimvp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SharedListsApimvpApplication {
    //Active "mem" profile to use in-memory database H2
    public static void main(String[] args) {
        SpringApplication.run(SharedListsApimvpApplication.class, args);
    }

    @Bean
    public String getVersion() {
        return "1.0.0";
    }


}
