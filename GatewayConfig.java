import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * simple api gateway routes
 */
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder b) {
        return b.routes()
            .route("order_commands", r -> r.path("/api/commands/**").uri("http://order-command:8080"))
            .route("order_query", r -> r.path("/api/query/**").uri("http://order-query:8080"))
            .build();
    }
}
