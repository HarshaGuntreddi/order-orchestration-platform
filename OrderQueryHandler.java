import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class OrderQueryHandler {

    private final ReactiveStringRedisTemplate redis;

    public OrderQueryHandler(ReactiveStringRedisTemplate redis) {
        this.redis = redis;
    }

    @GetMapping(path = "/api/query/order/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<String> get(@PathVariable String id) {
        // in real life: fetch denormalized json from redis or db
        return redis.opsForValue().get("order:" + id)
                .defaultIfEmpty("{"orderId":"" + id + "","status":"UNKNOWN"}");
    }
}
