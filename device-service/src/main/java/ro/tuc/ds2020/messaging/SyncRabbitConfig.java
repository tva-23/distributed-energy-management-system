package ro.tuc.ds2020.messaging;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Qualifier;
@Configuration
public class SyncRabbitConfig {
    public static final String EXCHANGE = "synchronization.events";
    public static final String DEVICE_QUEUE = "synchronization.queue";
    public static final String MONITORING_QUEUE = "synchronization.monitoring.queue";
    public static final String MONITORING_QUEUE_2 = "synchronization.monitoring.queue.2";
    @Bean public Jackson2JsonMessageConverter jsonMessageConverter(){return new Jackson2JsonMessageConverter();}
    @Bean public FanoutExchange synchronizationExchange(){return new FanoutExchange(EXCHANGE,true,false);}
    @Bean public Queue deviceSyncQueue(){return QueueBuilder.durable(DEVICE_QUEUE).build();}
    @Bean public Queue monitoringSyncQueue(){return QueueBuilder.durable(MONITORING_QUEUE).build();}
    @Bean public Queue monitoringSyncQueue2(){return QueueBuilder.durable(MONITORING_QUEUE_2).build();}
    @Bean public Binding monitoringSyncBinding2(@Qualifier("monitoringSyncQueue2") Queue queue,FanoutExchange synchronizationExchange){return BindingBuilder.bind(queue).to(synchronizationExchange);}
    @Bean public Binding deviceSyncBinding(@Qualifier("deviceSyncQueue") Queue deviceSyncQueue,FanoutExchange synchronizationExchange){return BindingBuilder.bind(deviceSyncQueue).to(synchronizationExchange);}
    @Bean public Binding monitoringSyncBinding(@Qualifier("monitoringSyncQueue") Queue monitoringSyncQueue,FanoutExchange synchronizationExchange){return BindingBuilder.bind(monitoringSyncQueue).to(synchronizationExchange);}
}
