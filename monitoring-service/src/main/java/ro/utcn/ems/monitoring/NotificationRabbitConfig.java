package ro.utcn.ems.monitoring;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
@Configuration public class NotificationRabbitConfig {
 @Bean public FanoutExchange notificationExchange(){return new FanoutExchange("ems.notifications",true,false);}
 @Bean public Queue websocketNotificationQueue(){return QueueBuilder.durable("websocket.notifications").build();}
 @Bean public Binding websocketNotificationBinding(@Qualifier("websocketNotificationQueue") Queue websocketNotificationQueue,FanoutExchange notificationExchange){return BindingBuilder.bind(websocketNotificationQueue).to(notificationExchange);}
}
