package wkalil.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import wkalil.backend.model.TicketOpen;

import java.util.UUID;

public interface TicketOpenRepository extends JpaRepository<TicketOpen, UUID> {
}
