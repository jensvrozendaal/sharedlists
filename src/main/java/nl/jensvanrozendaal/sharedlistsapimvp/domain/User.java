package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;

    @Column(unique = true)
    private String username;
    private String password;


    @Column(nullable = false)
    private String role;

    public User orElseThrow() {
        return this;
    }
}
