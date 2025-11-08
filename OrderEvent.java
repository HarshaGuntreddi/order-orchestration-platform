public record OrderEvent(
        String orderId,
        String type,
        String occurredAt
) {}
