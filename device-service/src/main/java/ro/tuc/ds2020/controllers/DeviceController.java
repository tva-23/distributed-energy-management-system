package ro.tuc.ds2020.controllers;
import java.util.*;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ro.tuc.ds2020.dtos.*;
import ro.tuc.ds2020.services.DeviceService;
@RestController @RequestMapping("/api/devices")
public class DeviceController {
    private final DeviceService service;
    public DeviceController(DeviceService service){this.service=service;}
    @GetMapping("/mine") @Operation(summary="Client: retrieve only devices associated with authenticated user")
    public List<DeviceDTO> mine(@RequestHeader(value="X-User-Id",required=false) String id){
        if(id==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Missing verified identity");
        try{return service.mine(UUID.fromString(id));}
        catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid identity");}
    }
    @GetMapping @Operation(summary="Admin: list all devices")
    public List<DeviceDTO> all(){return service.all();}
    @GetMapping("/{id}") @Operation(summary="Admin: get one device")
    public DeviceDTO get(@PathVariable UUID id){return service.get(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Admin: add device")
    public DeviceDTO create(@Valid @RequestBody DeviceDetailsDTO d){return service.create(d);}
    @PutMapping("/{id}") @Operation(summary="Admin: update device")
    public DeviceDTO update(@PathVariable UUID id,@Valid @RequestBody DeviceDetailsDTO d){return service.update(id,d);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Admin: remove device")
    public void delete(@PathVariable UUID id){service.delete(id);}
    @PutMapping("/{id}/assignment") @Operation(summary="Admin: assign device to existing user")
    public DeviceDTO assign(@PathVariable UUID id,@Valid @RequestBody AssignDeviceDTO body){return service.assign(id,body.userId());}
    @DeleteMapping("/{id}/assignment") @Operation(summary="Admin: remove assignment")
    public DeviceDTO unassign(@PathVariable UUID id){return service.unassign(id);}
}
