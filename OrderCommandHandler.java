import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.ReactiveKafkaProducerTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class OrderCommandHandler {

    private final ReactiveKafkaProducerTemplate<String, OrderEvent> producer;

    public OrderCommandHandler(ReactiveKafkaProducerTemplate<String, OrderEvent> producer) {
        this.producer = producer;
    }

    @PostMapping(path = "/api/commands/order", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<HttpStatus> create(@RequestBody OrderCreateRequest req) {
        OrderAggregate agg = new OrderAggregate();
        OrderEvent created = agg.toCreatedEvent();
        return producer.send("order.events", created.orderId(), created)
                .thenReturn(HttpStatus.ACCEPTED);
    }
}
