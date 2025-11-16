package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;

import java.util.List;
import java.util.UUID;

public interface GroupService {

    Group createGroup(String name, User owner);

    Group joinGroup(String joinCode, User user);

    List<Group> getGroupsForUser(User user);

    Group getById(UUID id);
}