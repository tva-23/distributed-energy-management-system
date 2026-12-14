package ro.tuc.ds2020.messaging;
import java.util.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ro.tuc.ds2020.entities.Device;
import ro.tuc.ds2020.repositories.DeviceRepository;
@Component
public class DeviceSyncPublisher {
    private final RabbitTemplate rabbit;
    private final DeviceRepository devices;
    public DeviceSyncPublisher(RabbitTemplate rabbit,DeviceRepository devices){this.rabbit=rabbit;this.devices=devices;}
    public void emit(Device device,String operation){
        Map<String,Object> e=new LinkedHashMap<>();
        e.put("type","DEVICE");e.put("operation",operation);e.put("id",device.getId().toString());
        e.put("name",device.getName());e.put("assignedUserId",device.getAssignedUserId()==null?null:device.getAssignedUserId().toString());
        e.put("maxConsumption",device.getMaxConsumption());
        rabbit.convertAndSend(SyncRabbitConfig.EXCHANGE,"",e,m->{m.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);return m;});
        System.out.println("SYNC published DEVICE "+operation+" id="+device.getId());
    }
    @EventListener(ApplicationReadyEvent.class) public void snapshot(){devices.findAll().forEach(d->emit(d,"UPSERT"));}
}
