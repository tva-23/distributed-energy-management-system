package ro.tuc.ds2020.controllers;
import java.util.*;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ro.tuc.ds2020.dtos.*;
import ro.tuc.ds2020.entities.Credential;
import ro.tuc.ds2020.services.AuthService;
@RestController @RequestMapping("/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    @PostMapping("/login") @Operation(summary="Public: login, receive JWT token")
    public AuthResponse login(@Valid @RequestBody LoginRequest d){return auth.login(d);}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Public: register a CLIENT account")
    public AuthResponse register(@Valid @RequestBody RegisterRequest d){return auth.register(d);}
    @GetMapping("/me") @Operation(summary="Authenticated: current user identity")
    public Map<String,String> me(@RequestHeader("X-User-Id") String id,@RequestHeader("X-User-Role") String role,
                                  @RequestHeader("X-Username") String username){
        return Map.of("userId",id,"role",role,"username",username);
    }
}
