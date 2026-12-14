package ro.utcn.ems.monitoring;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.amqp.core.Message;
import java.nio.charset.StandardCharsets;

@Component
public class MeasurementConsumer {
    private final ObjectMapper mapper;
    private final MeasurementService service;

    public MeasurementConsumer(ObjectMapper mapper, MeasurementService service) {
        this.mapper = mapper;
        this.service = service;
    }

    @RabbitListener(queues = "${monitoring.ingest-queue:monitoring.ingest.1}")
    public void consume(Message message) throws Exception {
        String json = new String(
                message.getBody(),
                StandardCharsets.UTF_8
        );

        System.out.println("RabbitMQ received: " + json);

        Measurement measurement =
                mapper.readValue(json, Measurement.class);

        service.saveAndAggregate(measurement);
    }
}
