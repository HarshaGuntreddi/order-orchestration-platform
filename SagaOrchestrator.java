import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * very small saga orchestrator sketch
 * listens to order events (via kafka listener in real code)
 * calls payment + inventory, publishes follow up events
 */
@Service
public class SagaOrchestrator {

    public Mono<Void> handleOrderCreated(OrderEvent event) {
        // pseudo:
        // 1) reserve inventory
        // 2) auth payment
        // 3) publish OrderReserved / OrderPaid / OrderFailed
        return Mono.empty();
    }
}
