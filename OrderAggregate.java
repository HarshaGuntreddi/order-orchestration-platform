import java.time.Instant;
import java.util.UUID;

public class OrderAggregate {

    public enum Status {
        CREATED, RESERVED, PAID, FAILED, CANCELLED, COMPLETED
    }

    private String orderId;
    private Status status;
    private Instant createdAt;

    public OrderAggregate() {
        this.orderId = UUID.randomUUID().toString();
        this.status = Status.CREATED;
        this.createdAt = Instant.now();
    }

    public String orderId() { return orderId; }
    public Status status() { return status; }

    public OrderEvent toCreatedEvent() {
        return new OrderEvent(orderId, "OrderCreated", createdAt.toString());
    }
}
