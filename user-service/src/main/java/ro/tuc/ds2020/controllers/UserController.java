package ro.tuc.ds2020.controllers;
import java.util.*;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2020.dtos.*;
import ro.tuc.ds2020.services.UserService;
@RestController @RequestMapping("/api/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service){this.service=service;}
    @GetMapping @Operation(summary="Admin: list all users")
    public List<UserDTO> all(){return service.all();}
    @GetMapping("/{id}") @Operation(summary="Admin: retrieve one user")
    public UserDTO one(@PathVariable UUID id){return service.get(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Admin: create user and login credentials")
    public UserDTO create(@Valid @RequestBody UserDetailsDTO d){return service.create(d);}
    @PutMapping("/{id}") @Operation(summary="Admin: update user and optional password")
    public UserDTO update(@PathVariable UUID id,@Valid @RequestBody UserUpdateDTO d){return service.update(id,d);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Admin: delete user, revoke credentials and unlink devices")
    public void delete(@PathVariable UUID id, @RequestHeader(value="X-User-Id",required=false) String actorId){
        if(id.toString().equals(actorId)) throw new org.springframework.web.server.ResponseStatusException(
            HttpStatus.CONFLICT,"Cannot delete your current account");
        service.delete(id);
    }
}
