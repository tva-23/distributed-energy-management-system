package ro.tuc.ds2020.messaging;
import java.util.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ro.tuc.ds2020.entities.UserAccount;
import ro.tuc.ds2020.repositories.UserRepository;
@Component
public class UserSyncPublisher {
    private final RabbitTemplate rabbit;
    private final UserRepository users;
    public UserSyncPublisher(RabbitTemplate rabbit, UserRepository users){this.rabbit=rabbit;this.users=users;}
    public void emit(UserAccount user,String operation){
        Map<String,Object> event=new LinkedHashMap<>();
        event.put("type","USER");event.put("operation",operation);event.put("id",user.getId().toString());
        event.put("username",user.getUsername());
        event.put("role",user.getRole().name());
        rabbit.convertAndSend(SyncRabbitConfig.EXCHANGE,"",event,m->{m.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);return m;});
        System.out.println("SYNC published USER "+operation+" id="+user.getId());
    }
    @EventListener(ApplicationReadyEvent.class)
    public void snapshot(){users.findAll().forEach(u->emit(u,"UPSERT"));}
}
