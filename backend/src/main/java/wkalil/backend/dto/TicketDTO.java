package wkalil.backend.dto;

import wkalil.backend.model.enums.TicketStatus;
import wkalil.backend.model.enums.UrgencyLevel;

public record TicketDTO(
        String id,
        String username,
        String email,
        String description,
        UrgencyLevel urgency,
        TicketStatus status,
        String createdAt,
        String updatedAt
) {
}
