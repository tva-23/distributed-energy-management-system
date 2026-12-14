package ro.tuc.ds2020.controllers;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ro.tuc.ds2020.entities.*;
import ro.tuc.ds2020.services.AuthService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VerificationControllerTest {
    private final AuthService auth=mock(AuthService.class);
    private final VerificationController controller=new VerificationController(auth);

    @Test void clientCannotSeeAdminUserList() {
        when(auth.verified("Bearer valid")).thenReturn(new Credential(UUID.randomUUID(),"client","hashed",Role.CLIENT));
        ResponseStatusException error=assertThrows(ResponseStatusException.class,
            ()->controller.verify("Bearer valid","/api/users","GET"));
        assertEquals(HttpStatus.FORBIDDEN,error.getStatusCode());
    }

    @Test void clientCanOnlyRequestOwnDevicesRoute() {
        UUID userId=UUID.randomUUID();
        when(auth.verified("Bearer valid")).thenReturn(new Credential(userId,"client","hashed",Role.CLIENT));
        var accepted=controller.verify("Bearer valid","/api/devices/mine","GET");
        assertEquals(HttpStatus.OK,accepted.getStatusCode());
        assertEquals(userId.toString(),accepted.getHeaders().getFirst("X-User-Id"));
        assertThrows(ResponseStatusException.class,()->controller.verify("Bearer valid","/api/devices","GET"));
    }

    @Test void adminCanSeeUserList() {
        when(auth.verified("Bearer valid")).thenReturn(new Credential(UUID.randomUUID(),"admin","hashed",Role.ADMIN));
        assertEquals(HttpStatus.OK,controller.verify("Bearer valid","/api/users","GET").getStatusCode());
    }
}
