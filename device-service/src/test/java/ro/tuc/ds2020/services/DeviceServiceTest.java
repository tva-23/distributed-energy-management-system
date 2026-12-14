package ro.tuc.ds2020.services;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ro.tuc.ds2020.entities.Device;
import ro.tuc.ds2020.repositories.DeviceRepository;
class DeviceServiceTest {
    @Test void myDevicesOnlyUsesAuthenticatedId() {
        DeviceRepository repo=mock(DeviceRepository.class);
        UUID owner=UUID.randomUUID();
        Device device=new Device(UUID.randomUUID(),"Meter A",new BigDecimal("100.00"),"Living room");
        device.assign(owner);
        when(repo.findByAssignedUserId(owner)).thenReturn(List.of(device));
        DeviceService service=new DeviceService(repo,mock(ro.tuc.ds2020.repositories.SynchronizedUserRepository.class),mock(ro.tuc.ds2020.messaging.DeviceSyncPublisher.class));
        assertEquals(1,service.mine(owner).size());
        verify(repo).findByAssignedUserId(owner);
        verify(repo,never()).findAll();
    }
}
