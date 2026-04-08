package wkalil.backend.dto;

import wkalil.backend.model.enums.TicketStatus;
import wkalil.backend.model.enums.UrgencyLevel;

public record TicketOpenDTO(
        String id,
        String username,
        String suporteAgent,
        String suporteAgentEmail,
        String email,
        String description,
        UrgencyLevel urgency,
        TicketStatus status,
        String createdAt,
        String updatedAt
) {
}
