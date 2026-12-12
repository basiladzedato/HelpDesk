package com.captain.helpdesk.dto;

import com.captain.helpdesk.entity.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record TicketStatusRequest(@NotNull TicketStatus status) {
}
