package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final SecureRandom random = new SecureRandom();

    public GroupServiceImpl(GroupRepository groupRepository, UserRepository userRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Group createGroup(String name, User owner) {
        Group group = new Group();
        group.setName(name);
        group.setJoinCode(generateUniqueJoinCode());
        group.getUsers().add(owner);
        return groupRepository.save(group);
    }

    @Override
    public Group joinGroup(String joinCode, User user) {
        Group group = groupRepository.findByJoinCode(joinCode)
                .orElseThrow(() -> new IllegalArgumentException("Groep met deze code bestaat niet"));
        group.getUsers().add(user);
        return group;
    }

    @Override
    public List<Group> getGroupsForUser(User user) {
        // simpelste manier: alles loaden en filteren
        // voor echte productie: custom query in GroupRepository (join op group_users)
        return groupRepository.findAll().stream()
                .filter(g -> g.getUsers().contains(user))
                .toList();
    }

    @Override
    public Group getById(UUID id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Groep niet gevonden"));
    }

    private String generateUniqueJoinCode() {
        while (true) {
            String code = randomCode();
            if (!groupRepository.existsByJoinCode(code)) {
                return code;
            }
        }
    }

    private String randomCode() {
        byte[] bytes = new byte[6]; // 6 bytes ~ 8 chars Base64
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}