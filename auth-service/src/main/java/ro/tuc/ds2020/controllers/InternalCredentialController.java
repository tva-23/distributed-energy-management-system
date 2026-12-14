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
import ro.tuc.ds2020.services.AuthService;
@RestController @RequestMapping("/internal/credentials")
public class InternalCredentialController {
    private final AuthService service;
    @Value("${services.internal-token}") private String expected;
    public InternalCredentialController(AuthService service){this.service=service;}
    private void check(String token){
        if(token==null||!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),token.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Internal authorization failed");
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestHeader(value="X-Internal-Token",required=false) String token,@Valid @RequestBody CredentialCreateDTO d){check(token);service.createCredential(d);}
    @PutMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@RequestHeader(value="X-Internal-Token",required=false) String token,@PathVariable UUID id,@Valid @RequestBody CredentialUpdateDTO d){check(token);service.updateCredential(id,d);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value="X-Internal-Token",required=false) String token,@PathVariable UUID id){check(token);service.deleteCredential(id);}
}
