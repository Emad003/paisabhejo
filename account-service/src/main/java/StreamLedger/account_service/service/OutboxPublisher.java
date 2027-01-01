package StreamLedger.account_service.service;


import StreamLedger.account_service.entity.OutboxEvent;
import StreamLedger.account_service.repository.OutboxRepository;
import java.util.concurrent.TimeUnit;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxPublisher {

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;

    public OutboxPublisher(OutboxRepository outbox, KafkaTemplate<String, String> kafka) {
        this.outbox = outbox;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelay = 2000)
    public void publish() throws Exception {
        for (OutboxEvent event : outbox.findTop50BySentFalseOrderById()) {
            kafka.send("transfers", event.getPayload()).get(10, TimeUnit.SECONDS);
            event.markSent();
            outbox.save(event);
        }
    }
}