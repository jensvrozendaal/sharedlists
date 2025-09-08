package nl.jensvanrozendaal.sharedlistsapi.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "group_memberships")
public class GroupMembership {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Group group;

    @ManyToOne(optional = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MembershipRole role;

    protected GroupMembership() {}

    public GroupMembership(Group group, User user, MembershipRole role) {
        this.group = group;
        this.user = user;
        this.role = role;
    }

    public Long getId() { return id; }
    public Group getGroup() { return group; }
    public User getUser() { return user; }
    public MembershipRole getRole() { return role; }

    public void setRole(MembershipRole role) { this.role = role; }
}
