package ro.utcn.ems.monitoring;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class MeasurementServiceTest {
 @Test void refusesNegativeEnergy(){
    MeasurementService service=new MeasurementService(mock(JdbcTemplate.class),mock(org.springframework.amqp.rabbit.core.RabbitTemplate.class));
    assertThrows(IllegalArgumentException.class,()->service.saveAndAggregate(
      new Measurement(LocalDateTime.now(),"test-uuid",new BigDecimal("-0.1"))));
 }
 @Test void roundsToContainingHour(){
    JdbcTemplate jdbc=mock(JdbcTemplate.class);
    when(jdbc.queryForObject(anyString(),eq(BigDecimal.class),any(),any(),any())).thenReturn(new BigDecimal("0.75"));
    MeasurementService service=new MeasurementService(jdbc,mock(org.springframework.amqp.rabbit.core.RabbitTemplate.class));
    when(jdbc.queryForList(contains("synchronized_devices"), eq("abc"))).thenReturn(java.util.Collections.emptyList());
    service.saveAndAggregate(new Measurement(LocalDateTime.of(2026,11,16,13,40),"abc",new BigDecimal("0.1")));
    verify(jdbc).update(contains("hourly_consumption"),eq("abc"),eq(LocalDateTime.of(2026,11,16,13,0)),eq(new BigDecimal("0.75")));
 }
}
