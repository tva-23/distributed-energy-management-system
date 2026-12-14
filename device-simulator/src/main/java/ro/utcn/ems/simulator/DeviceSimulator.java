package ro.utcn.ems.simulator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

public class DeviceSimulator {
    private static final String QUEUE = "device.measurements";

    public static void main(String[] args) throws Exception {
        String deviceId = args.length > 0 ? args[0] : "1";
        int sleepSeconds = Integer.parseInt(args.length > 1 ? args[1] : "600");
        int count = Integer.parseInt(args.length > 2 ? args[2] : "0"); // 0 = infinite
        String host = System.getenv().getOrDefault("RABBIT_HOST", "localhost");
        String username = System.getenv().getOrDefault("RABBIT_USER", "ems");
        String password = System.getenv().getOrDefault("RABBIT_PASSWORD", "ems_dev_password");
        if (deviceId.isBlank() || sleepSeconds < 0 || count < 0) {
            throw new IllegalArgumentException("non-empty deviceId, sleepSeconds >= 0 and count >= 0 required");
        }

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(host);
        factory.setPort(Integer.parseInt(System.getenv().getOrDefault("RABBIT_PORT","5672")));
        factory.setUsername(username);
        factory.setPassword(password);
        factory.setAutomaticRecoveryEnabled(true);
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        Random random = new Random();
        double baseLoadKw = 0.5 + random.nextDouble() * 1.5;
        LocalDateTime simulatedTime = LocalDateTime.now().withSecond(0).withNano(0);
        simulatedTime = simulatedTime.withMinute((simulatedTime.getMinute() / 10) * 10);
        try (Connection connection = factory.newConnection(); Channel channel = connection.createChannel()) {
            channel.queueDeclare(QUEUE, true, false, false, null);
            for (int i = 0; count == 0 || i < count; i++) {
                int hour = simulatedTime.getHour();
                double factor = hour < 6 ? 0.35 : hour < 17 ? 0.8 : 1.5;
                double fluctuation = 0.85 + random.nextDouble() * 0.3;
                // kWh for exactly one 10-minute interval: kW * (10 / 60) hours.
                BigDecimal kwh = BigDecimal.valueOf(baseLoadKw * factor * fluctuation / 6.0)
                        .setScale(5, RoundingMode.HALF_UP);
                String json = mapper.writeValueAsString(Map.of(
                        "timestamp", simulatedTime.toString(),
                        "device_id", deviceId,
                        "measurement_value", kwh));
                channel.basicPublish("", QUEUE,
                        new AMQP.BasicProperties.Builder().contentType("application/json")
                                .deliveryMode(2).build(), json.getBytes(StandardCharsets.UTF_8));
                System.out.println("Sent: " + json);
                simulatedTime = simulatedTime.plusMinutes(10);
                if (count == 0 || i + 1 < count) Thread.sleep(sleepSeconds * 1000L);
            }
        }
    }
}
