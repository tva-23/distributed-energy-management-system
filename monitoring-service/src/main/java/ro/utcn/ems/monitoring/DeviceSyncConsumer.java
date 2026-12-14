package ro.utcn.ems.monitoring;
import java.util.Map;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
@Component
public class DeviceSyncConsumer {
    private final JdbcTemplate jdbc;
    public DeviceSyncConsumer(JdbcTemplate jdbc){this.jdbc=jdbc;}
    @RabbitListener(queues="${monitoring.sync-queue:synchronization.monitoring.queue}")
    public void consume(Map<String,Object> e){
        if(!"DEVICE".equals(e.get("type")))return;
        String id=(String)e.get("id");
        if("DELETE".equals(e.get("operation"))){
            jdbc.update("DELETE FROM synchronized_devices WHERE device_id=?",id);
        }else{
            jdbc.update("INSERT INTO synchronized_devices(device_id,name,assigned_user_id,max_consumption) VALUES(?,?,?,?) "+
                "ON DUPLICATE KEY UPDATE name=VALUES(name),assigned_user_id=VALUES(assigned_user_id),max_consumption=VALUES(max_consumption)",
                id,e.get("name"),e.get("assignedUserId"),e.get("maxConsumption"));
        }
        System.out.println("SYNC consumed DEVICE "+e.get("operation")+" id="+id);
    }
}
