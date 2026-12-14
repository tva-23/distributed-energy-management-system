package ro.tuc.ds2020.messaging;
import java.util.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.tuc.ds2020.entities.*;
import ro.tuc.ds2020.repositories.*;
@Component
public class UserSyncConsumer {
    private final SynchronizedUserRepository users;
    private final DeviceRepository devices;
    private final DeviceSyncPublisher deviceEvents;
    public UserSyncConsumer(SynchronizedUserRepository users,DeviceRepository devices,DeviceSyncPublisher deviceEvents){
        this.users=users;this.devices=devices;this.deviceEvents=deviceEvents;
    }
    @RabbitListener(queues=SyncRabbitConfig.DEVICE_QUEUE)
    @Transactional
    public void receive(Map<String,Object> event){
        if(!"USER".equals(event.get("type")))return;
        UUID id=UUID.fromString((String)event.get("id"));
        if("DELETE".equals(event.get("operation"))){
            for(Device device:devices.findByAssignedUserId(id)){
                device.assign(null);devices.save(device);deviceEvents.emit(device,"UPSERT");
            }
            users.deleteById(id);
        }else{
            String username=String.valueOf(event.get("username"));
            SynchronizedUser user=users.findById(id).orElseGet(()->new SynchronizedUser(id,username));
            user.setUsername(username);users.save(user);
        }
        System.out.println("SYNC consumed USER "+event.get("operation")+" id="+id);
    }
}
