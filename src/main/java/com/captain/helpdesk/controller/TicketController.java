package com.captain.helpdesk.controller;

import com.captain.helpdesk.dto.TicketResponseDTO;
import com.captain.helpdesk.dto.TicketStatusRequest;
import com.captain.helpdesk.entity.Ticket;
import com.captain.helpdesk.services.TicketService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://127.0.0.1:5500")
@RequestMapping("/api")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/tickets")
    public List<TicketResponseDTO> getTickets(Authentication authentication) {
        if (isSupport(authentication)) {
            return ticketService.getAllTickets();
        }
        return ticketService.getTicketsForUser(authentication.getName());
    }

    @GetMapping("/tickets/{id}")
    public TicketResponseDTO getTicketById(@PathVariable Long id, Authentication authentication) {
        return ticketService.getTicketById(id, authentication.getName(), isSupport(authentication));
    }

    @PostMapping("/tickets")
    public TicketResponseDTO createTicket(@Valid @RequestBody Ticket ticket, Authentication authentication) {
        return ticketService.createTicket(ticket, authentication.getName());
    }

    @PutMapping("/tickets/{id}")
    public Ticket updateTicket(@PathVariable long id, @RequestBody Ticket ticket) {
        return ticketService.changeTicketStatus(id, ticket);
    }

    @PreAuthorize("hasRole('SUPPORT')")
    @DeleteMapping("/tickets/{id}")
    public void deleteTicket(@PathVariable long id) {
        ticketService.deleteTicketById(id);
    }

    @PutMapping("/tickets/{id}/status")
    @PreAuthorize("hasRole('SUPPORT')")
    public TicketResponseDTO changeStatus(@PathVariable Long id, @Valid @RequestBody TicketStatusRequest request) {
        return ticketService.changeStatus(id, request.status());
    }

    private boolean isSupport(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_SUPPORT"));
    }
}
