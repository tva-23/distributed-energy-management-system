package ro.utcn.ems.monitoring;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Measurement(
        LocalDateTime timestamp,
        @JsonProperty("device_id") String deviceId,
        @JsonProperty("measurement_value") BigDecimal measurementValue) {
}
