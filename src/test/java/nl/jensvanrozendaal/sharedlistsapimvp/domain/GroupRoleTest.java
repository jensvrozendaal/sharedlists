package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GroupRoleTest {

    @Test
    void enum_has_all_expected_values() {
        GroupRole[] roles = GroupRole.values();

        assertThat(roles).hasSize(3).contains(GroupRole.USER, GroupRole.ADMIN, GroupRole.OWNER);
    }

    @Test
    void valueOf_returns_correct_role() {
        assertThat(GroupRole.valueOf("USER")).isEqualTo(GroupRole.USER);
        assertThat(GroupRole.valueOf("ADMIN")).isEqualTo(GroupRole.ADMIN);
        assertThat(GroupRole.valueOf("OWNER")).isEqualTo(GroupRole.OWNER);
    }
}
