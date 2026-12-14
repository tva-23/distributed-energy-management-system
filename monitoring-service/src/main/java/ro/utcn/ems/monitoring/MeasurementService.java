package ro.utcn.ems.monitoring;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.dao.DuplicateKeyException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class MeasurementService {
    private final JdbcTemplate jdbc;
    private final RabbitTemplate rabbit;

    public MeasurementService(JdbcTemplate jdbc, RabbitTemplate rabbit) { this.jdbc = jdbc; this.rabbit = rabbit; }

    @Transactional
    public void saveAndAggregate(Measurement m) {
        if (m.timestamp() == null || m.deviceId() == null || m.deviceId().isBlank() ||
                m.measurementValue() == null || m.measurementValue().signum() < 0) {
            throw new IllegalArgumentException("Invalid measurement");
        }
        LocalDateTime hour = m.timestamp().truncatedTo(ChronoUnit.HOURS);
        // Duplicates (same device/timestamp) do not increase the total twice.
        jdbc.update("INSERT IGNORE INTO device_measurements (device_id, measured_at, energy_kwh) VALUES (?, ?, ?)",
                m.deviceId(), m.timestamp(), m.measurementValue());
        BigDecimal sum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(energy_kwh), 0) FROM device_measurements " +
                "WHERE device_id = ? AND measured_at >= ? AND measured_at < ?",
                BigDecimal.class, m.deviceId(), hour, hour.plusHours(1));
        jdbc.update("INSERT INTO hourly_consumption (device_id, hour_start, total_kwh) " +
                        "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE total_kwh = VALUES(total_kwh)",
                m.deviceId(), hour, sum);
        // Alert fires once per device/hour when the accumulated total first exceeds
        // the hourly maxConsumption synced from the Device Service.
        var devices = jdbc.queryForList("SELECT assigned_user_id,max_consumption FROM synchronized_devices WHERE device_id=?",m.deviceId());
        if (!devices.isEmpty() && devices.get(0).get("assigned_user_id") != null && devices.get(0).get("max_consumption") != null) {
            Map<String,Object> d=devices.get(0);
            BigDecimal limit=(BigDecimal)d.get("max_consumption");
            if(limit.signum()>0 && sum.compareTo(limit)>0) {
                int inserted=jdbc.update("INSERT IGNORE INTO consumption_alerts(device_id,hour_start,total_kwh,threshold_kwh) VALUES(?,?,?,?)",
                        m.deviceId(),hour,sum,limit);
                if(inserted==1){
                    Map<String,Object> event=new LinkedHashMap<>();
                    event.put("type","OVERCONSUMPTION");event.put("deviceId",m.deviceId());
                    event.put("userId",d.get("assigned_user_id")); event.put("hour",hour.toString());
                    event.put("totalKwh",sum);event.put("thresholdKwh",limit);
                    // Enqueue in the same RabbitMQ broker; websocket-service is an independent consumer.
                    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                        @Override public void afterCommit() { rabbit.convertAndSend("ems.notifications","",event); }
                    });
                }
            }
        }
        System.out.printf("Saved device=%s timestamp=%s energy=%s kWh | hour=%s total=%s kWh%n",
                m.deviceId(), m.timestamp(), m.measurementValue(), hour, sum);
    }
}
