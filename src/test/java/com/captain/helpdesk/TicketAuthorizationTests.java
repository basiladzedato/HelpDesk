package com.captain.helpdesk;

import com.captain.helpdesk.entity.Role;
import com.captain.helpdesk.entity.Ticket;
import com.captain.helpdesk.entity.TicketStatus;
import com.captain.helpdesk.entity.User;
import com.captain.helpdesk.repository.TicketRepository;
import com.captain.helpdesk.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TicketAuthorizationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void clearDatabase() {
        ticketRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void ticketOwnerCanReadTicket() throws Exception {
        Ticket ticket = createTicketFor("alice");

        mockMvc.perform(get("/api/tickets/{id}", ticket.getId()).with(user("alice").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    void anotherUserCannotReadTicketById() throws Exception {
        Ticket ticket = createTicketFor("alice");

        mockMvc.perform(get("/api/tickets/{id}", ticket.getId()).with(user("bob").roles("USER")))
                .andExpect(status().isNotFound());
    }

    @Test
    void supportCanReadAnotherUsersTicket() throws Exception {
        Ticket ticket = createTicketFor("alice");

        mockMvc.perform(get("/api/tickets/{id}", ticket.getId()).with(user("support").roles("SUPPORT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    void regularUserCannotChangeTicketStatus() throws Exception {
        Ticket ticket = createTicketFor("alice");

        mockMvc.perform(put("/api/tickets/{id}/status", ticket.getId())
                        .with(user("alice").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void supportCanChangeTicketStatus() throws Exception {
        Ticket ticket = createTicketFor("alice");

        mockMvc.perform(put("/api/tickets/{id}/status", ticket.getId())
                        .with(user("support").roles("SUPPORT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }

    private Ticket createTicketFor(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("unused-in-test");
        user.setRole(Role.USER);
        User savedUser = userRepository.save(user);

        Ticket ticket = new Ticket();
        ticket.setTitle("Account access");
        ticket.setDescription("Cannot sign in");
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setUser(savedUser);
        return ticketRepository.save(ticket);
    }
}
