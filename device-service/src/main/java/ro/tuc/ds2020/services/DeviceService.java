package ro.tuc.ds2020.services;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ro.tuc.ds2020.dtos.*;
import ro.tuc.ds2020.dtos.builders.DeviceBuilder;
import ro.tuc.ds2020.entities.Device;
import ro.tuc.ds2020.repositories.DeviceRepository;
import ro.tuc.ds2020.repositories.SynchronizedUserRepository;
import ro.tuc.ds2020.messaging.DeviceSyncPublisher;
@Service
public class DeviceService {
    private final DeviceRepository repo;
    private final SynchronizedUserRepository synchronizedUsers;
    private final DeviceSyncPublisher sync;
    public DeviceService(DeviceRepository repo,SynchronizedUserRepository synchronizedUsers,DeviceSyncPublisher sync){this.repo=repo;this.synchronizedUsers=synchronizedUsers;this.sync=sync;}
    public List<DeviceDTO> all(){return repo.findAll().stream().map(DeviceBuilder::toDTO).toList();}
    public DeviceDTO get(UUID id){return DeviceBuilder.toDTO(device(id));}
    private Device device(UUID id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Device not found"));}
    public DeviceDTO create(DeviceDetailsDTO d){
        Device saved=repo.save(new Device(UUID.randomUUID(),d.name(),d.maxConsumption(),d.description()));
        sync.emit(saved,"UPSERT");return DeviceBuilder.toDTO(saved);
    }
    public DeviceDTO update(UUID id,DeviceDetailsDTO d){
        Device entity=device(id);entity.update(d.name(),d.maxConsumption(),d.description());
        Device saved=repo.save(entity);sync.emit(saved,"UPSERT");return DeviceBuilder.toDTO(saved);
    }
    public void delete(UUID id){Device d=device(id);repo.deleteById(id);sync.emit(d,"DELETE");}
    public DeviceDTO assign(UUID deviceId,UUID userId){
        if(!synchronizedUsers.existsById(userId))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"User not synchronized yet; retry after event processing");
        Device entity=device(deviceId);entity.assign(userId);
        Device saved=repo.save(entity);sync.emit(saved,"UPSERT");return DeviceBuilder.toDTO(saved);
    }
    public DeviceDTO unassign(UUID id){Device entity=device(id);entity.assign(null);Device saved=repo.save(entity);sync.emit(saved,"UPSERT");return DeviceBuilder.toDTO(saved);}
    public List<DeviceDTO> mine(UUID userId){return repo.findByAssignedUserId(userId).stream().map(DeviceBuilder::toDTO).toList();}
    public void removeAssignments(UUID userId){
        for(Device d:repo.findByAssignedUserId(userId)){d.assign(null);repo.save(d);sync.emit(d,"UPSERT");}
    }
}
