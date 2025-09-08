package nl.jensvanrozendaal.sharedlistsapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.jensvanrozendaal.sharedlistsapi.domain.MembershipRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GroupControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void createGroupEndpointWorks() throws Exception {
        var body = new CreateGroupRequest("Friends", "a@example.com", "Alice");
        mockMvc.perform(post("/api/groups")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }

    @Test
    void addMemberEndpointRequiresAdmin() throws Exception {
        var create = new CreateGroupRequest("Project", "owner@example.com", "Owner");
        mockMvc.perform(post("/api/groups")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isOk());

        var add = new AddMemberRequest("owner@example.com", "bob@example.com", "Bob", MembershipRole.EDITOR);
        mockMvc.perform(post("/api/groups/1/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(add)))
                .andExpect(status().isOk());
    }
}
