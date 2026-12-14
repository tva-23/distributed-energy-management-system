package ro.tuc.ds2020.controllers;
import java.net.URI;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ro.tuc.ds2020.entities.Credential;
import ro.tuc.ds2020.entities.Role;
import ro.tuc.ds2020.services.AuthService;
@RestController
public class VerificationController {
    private final AuthService auth;
    public VerificationController(AuthService auth){this.auth=auth;}
    // Invocat de middleware-ul Traefik forwardAuth, nu direct de frontend.
    @GetMapping("/internal/verify")
    public ResponseEntity<Void> verify(
        @RequestHeader(value="Authorization",required=false) String authorization,
        @RequestHeader(value="X-Forwarded-Uri",required=false) String forwardedUri,
        @RequestHeader(value="X-Forwarded-Method",required=false) String forwardedMethod){
        Credential c=auth.verified(authorization);
        String path;
        try{path=forwardedUri==null?"":URI.create(forwardedUri).getPath();}
        catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Bad route");}
        String method=forwardedMethod==null?"":forwardedMethod.toUpperCase(Locale.ROOT);
        boolean allowed=false;
        if(path.equals("/auth/me"))allowed=method.equals("GET");
        else if(path.equals("/api/realtime/ticket"))allowed=method.equals("POST");
        else if(path.equals("/api/support/messages"))allowed=method.equals("GET")||method.equals("POST");
        else if(path.equals("/api/support/conversations"))allowed=method.equals("GET") && c.getRole()==Role.ADMIN;
        else if(path.equals("/api/devices/mine"))allowed=method.equals("GET");
        else if(path.matches("/api/monitoring/devices/[0-9a-fA-F-]{36}/daily"))allowed=method.equals("GET") && c.getRole()==Role.CLIENT;
        else if(path.equals("/api/users")||path.startsWith("/api/users/")||
                path.equals("/api/devices")||path.startsWith("/api/devices/")||
                path.startsWith("/docs/users/")||path.startsWith("/docs/devices/")||path.startsWith("/docs/auth/"))
            allowed=c.getRole()==Role.ADMIN;
        if(!allowed)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Role cannot access this resource");
        HttpHeaders responseHeaders=new HttpHeaders();
        responseHeaders.set("X-User-Id",c.getUserId().toString());
        responseHeaders.set("X-User-Role",c.getRole().name());
        responseHeaders.set("X-Username",c.getUsername());
        return new ResponseEntity<>(responseHeaders,HttpStatus.OK);
    }
}
