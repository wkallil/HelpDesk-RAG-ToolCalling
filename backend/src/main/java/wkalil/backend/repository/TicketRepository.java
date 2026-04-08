package wkalil.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import wkalil.backend.model.Ticket;

import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {
}
