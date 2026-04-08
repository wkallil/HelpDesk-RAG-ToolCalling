package wkalil.backend.config.rabbitmq;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import wkalil.backend.model.Ticket;
import wkalil.backend.model.TicketOpen;
import wkalil.backend.repository.TicketOpenRepository;

@Component
public class TicketConsumer {

    private final TicketOpenRepository repository;

    public TicketConsumer(TicketOpenRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = "ticket.queue")
    public void consumer(Ticket ticket) {
        TicketOpen ticketOpen = new TicketOpen();

        ticketOpen.setId(ticket.getId());
        ticketOpen.setUsername(ticket.getUsername());
        ticketOpen.setEmail(ticket.getEmail());
        ticketOpen.setDescription(ticket.getDescription());
        ticketOpen.setUrgency(ticket.getUrgency());
        ticketOpen.setStatus(ticket.getStatus());
        ticketOpen.setCreatedAt(ticket.getCreatedAt());
        ticketOpen.setUpdatedAt(ticket.getUpdatedAt());

        repository.save(ticketOpen);
    }
}
