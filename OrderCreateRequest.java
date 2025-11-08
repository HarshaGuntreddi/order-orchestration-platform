public record OrderCreateRequest(
        String customerId,
        String sku,
        int quantity
) {}
