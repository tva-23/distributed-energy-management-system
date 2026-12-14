package ro.tuc.ds2020.controllers;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ro.tuc.ds2020.dtos.*;
import ro.tuc.ds2020.services.UserService;
@RestController @RequestMapping("/internal/users")
public class InternalUserController {
    private final UserService service;
    @Value("${services.internal-token}") private String expected;
    public InternalUserController(UserService service){this.service=service;}
    private void check(String token){
        if(token==null||!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),token.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Internal authorization failed");
    }
    @GetMapping("/{id}") public UserDTO get(@RequestHeader(value="X-Internal-Token",required=false) String token,@PathVariable UUID id){check(token);return service.get(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public UserDTO create(@RequestHeader(value="X-Internal-Token",required=false) String token,@Valid @RequestBody InternalUserDTO d){check(token);return service.internalCreate(d);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value="X-Internal-Token",required=false) String token,@PathVariable UUID id){check(token);service.internalDelete(id);}
}
