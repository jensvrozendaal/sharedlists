package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "polls")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "poll_type", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("POLL")
public class Poll {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdBy;

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PollOption> options = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    // Constructors, getters, setters

    public Poll() {
        // default constructor
    }

    public void addOption(PollOption option) {
        option.setPoll(this);
        this.options.add(option);
    }

    public void removeOption(PollOption option) {
        option.setPoll(null);
        this.options.remove(option);
    }

}
