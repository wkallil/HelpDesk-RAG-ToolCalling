package wkalil.backend.config.rabbitmq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Configuration;
import wkalil.backend.model.Ticket;

@Configuration
public class TicketProducer {

    private RabbitTemplate rabbitTemplate;

    public TicketProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendTicketCreated(Ticket ticket) {
        rabbitTemplate.convertAndSend(
                "ticket.exchange",
                "ticket.created",
                ticket
        );
    }
}
