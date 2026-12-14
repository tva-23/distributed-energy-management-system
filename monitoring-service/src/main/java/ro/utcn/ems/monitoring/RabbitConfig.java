package ro.utcn.ems.monitoring;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class RabbitConfig {
    // Only the Load Balancer consumes the original A2 central queue.
    public static final String DATA_QUEUE = "device.measurements";
    @Bean public Queue ingestQueue(@Value("${monitoring.ingest-queue:monitoring.ingest.1}") String queue) {
        return new Queue(queue,true);
    }
}
