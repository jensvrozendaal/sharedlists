package nl.jensvanrozendaal.sharedlistsapi.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "shared_lists")
public class SharedList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Group group;

    @Column(nullable = false)
    private String name;

    protected SharedList() {}

    public SharedList(Group group, String name) {
        this.group = group;
        this.name = name;
    }

    public Long getId() { return id; }
    public Group getGroup() { return group; }
    public String getName() { return name; }
}