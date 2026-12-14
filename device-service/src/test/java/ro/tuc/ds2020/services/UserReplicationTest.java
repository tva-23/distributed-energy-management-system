package ro.tuc.ds2020.services;
import java.util.*;
import org.junit.jupiter.api.Test;
import ro.tuc.ds2020.messaging.*;
import ro.tuc.ds2020.repositories.*;
import ro.tuc.ds2020.entities.*;
import static org.mockito.Mockito.*;
class UserReplicationTest {
 @Test void userUpsertIsSavedToLocalDatabase(){
   var users=mock(SynchronizedUserRepository.class);
   var devices=mock(DeviceRepository.class);
   var publisher=mock(DeviceSyncPublisher.class);
   UUID id=UUID.randomUUID();
   when(users.findById(id)).thenReturn(Optional.empty());
   new UserSyncConsumer(users,devices,publisher).receive(Map.of("type","USER","operation","UPSERT","id",id.toString(),"username","alice"));
   verify(users).save(any(SynchronizedUser.class));
 }
}
