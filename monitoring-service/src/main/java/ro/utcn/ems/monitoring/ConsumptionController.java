package ro.utcn.ems.monitoring;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;
@RestController @RequestMapping("/api/monitoring")
public class ConsumptionController {
    private final JdbcTemplate jdbc;
    public ConsumptionController(JdbcTemplate jdbc){this.jdbc=jdbc;}
    // Ownership is checked in the monitoring database, not trusted from the query string.
    // Traefik forwards X-User-Id only after JWT verification by auth-service.
    @GetMapping("/devices/{deviceId}/daily")
    public List<Map<String,Object>> daily(@PathVariable UUID deviceId,
            @RequestHeader("X-User-Id") UUID currentUser,
            @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate day){
        List<Integer> owned=jdbc.queryForList(
           "SELECT 1 FROM synchronized_devices WHERE device_id=? AND assigned_user_id=?",
           Integer.class,deviceId.toString(),currentUser.toString());
        if(owned.isEmpty())throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Device not assigned to current user");
        return jdbc.queryForList("SELECT hour_start,total_kwh FROM hourly_consumption "+
            "WHERE device_id=? AND hour_start>=? AND hour_start<? ORDER BY hour_start",
            deviceId.toString(),day.atStartOfDay(),day.plusDays(1).atStartOfDay());
    }
}
