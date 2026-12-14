package ro.tuc.ds2020.services;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ro.tuc.ds2020.entities.*;
import ro.tuc.ds2020.repositories.UserRepository;
class UserServiceTest {
    @Test void convertsEntitiesToDtos() {
        UserRepository repo=mock(UserRepository.class);
        UUID id=UUID.randomUUID();
        when(repo.findAll()).thenReturn(List.of(new UserAccount(id,"alex","Alex Test","alex@example.com",Role.CLIENT)));
        UserService service=new UserService(repo,mock(ro.tuc.ds2020.messaging.UserSyncPublisher.class));
        assertEquals(id,service.all().get(0).id());
        assertEquals("alex",service.all().get(0).username());
    }
    @Test void returnsNotFoundForUnknownUser() {
        UserRepository repo=mock(UserRepository.class);
        when(repo.findById(any())).thenReturn(Optional.empty());
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->new UserService(repo,mock(ro.tuc.ds2020.messaging.UserSyncPublisher.class)).get(UUID.randomUUID()));
    }
}
