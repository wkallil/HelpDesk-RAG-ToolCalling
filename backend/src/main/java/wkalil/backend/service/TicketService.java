package wkalil.backend.service;

import org.springframework.stereotype.Service;
import wkalil.backend.repository.TicketRepository;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

}
