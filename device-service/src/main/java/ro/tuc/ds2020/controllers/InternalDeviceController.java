package ro.tuc.ds2020.controllers;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ro.tuc.ds2020.services.DeviceService;
@RestController @RequestMapping("/internal/devices")
public class InternalDeviceController {
    private final DeviceService service;
    @Value("${services.internal-token}") private String expected;
    public InternalDeviceController(DeviceService service){this.service=service;}
    @DeleteMapping("/assignments/{userId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@RequestHeader(value="X-Internal-Token",required=false) String token,@PathVariable UUID userId){
        if(token==null||!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),token.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Internal authorization failed");
        service.removeAssignments(userId);
    }
}
