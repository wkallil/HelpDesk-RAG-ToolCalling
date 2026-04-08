package wkalil.backend.mapper;

import org.springframework.stereotype.Component;
import wkalil.backend.dto.TicketDTO;
import wkalil.backend.model.Ticket;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class TicketMapper {

    public Ticket toEntity(TicketDTO ticketDTO) {
        Ticket ticket = new Ticket();

        ticket.setId(UUID.fromString(ticketDTO.id()));
        ticket.setUsername(ticketDTO.username());
        ticket.setEmail(ticketDTO.email());
        ticket.setDescription(ticketDTO.description());
        ticket.setUrgency(ticketDTO.urgency());
        ticket.setStatus(ticketDTO.status());
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());

        return ticket;
    }

    public TicketDTO toDTO(Ticket ticket) {
        return new TicketDTO(
                ticket.getId().toString(),
                ticket.getUsername(),
                ticket.getEmail(),
                ticket.getDescription(),
                ticket.getUrgency(),
                ticket.getStatus(),
                ticket.getCreatedAt().toString(),
                ticket.getUpdatedAt().toString()
        );
    }

}
