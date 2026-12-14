package ro.tuc.ds2020.services;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import ro.tuc.ds2020.entities.*;
import ro.tuc.ds2020.dtos.*;
import ro.tuc.ds2020.dtos.builders.UserBuilder;
import ro.tuc.ds2020.repositories.UserRepository;
import ro.tuc.ds2020.messaging.UserSyncPublisher;
@Service
public class UserService {
    private final UserRepository repo;
    private final UserSyncPublisher sync;
    private final RestTemplate http = new RestTemplate();
    @Value("${services.auth-url:http://localhost:8083}") private String authUrl;
    @Value("${services.internal-token}") private String secret;
    public UserService(UserRepository repo,UserSyncPublisher sync) {this.repo=repo;this.sync=sync;}
    private HttpHeaders headers(){HttpHeaders h=new HttpHeaders();h.set("X-Internal-Token",secret);return h;}
    public List<UserDTO> all(){return repo.findAll().stream().map(UserBuilder::toDTO).toList();}
    public UserDTO get(UUID id){return UserBuilder.toDTO(repo.findById(id).orElseThrow(
        ()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found")));}
    public UserDTO create(UserDetailsDTO d){
        if (repo.existsByUsername(d.username())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Username exists");
        UUID id=UUID.randomUUID();
        UserAccount u=repo.save(new UserAccount(id,d.username(),d.fullName(),d.email(),d.role()));
        try {
            Map<String,Object> payload=new HashMap<>();
            payload.put("userId",id);payload.put("username",d.username());
            payload.put("password",d.password());payload.put("role",d.role().name());
            http.exchange(authUrl+"/internal/credentials",HttpMethod.POST,new HttpEntity<>(payload,headers()),Void.class);
        } catch (RestClientException ex) {
            repo.deleteById(id);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Credential service unavailable or username already used",ex);
        }
        sync.emit(u,"UPSERT");
        return UserBuilder.toDTO(u);
    }
    public UserDTO update(UUID id,UserUpdateDTO d){
        UserAccount u=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        if(u.getRole()==Role.ADMIN && d.role()!=Role.ADMIN && repo.countByRole(Role.ADMIN)<=1)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Cannot demote the last administrator");
        if (repo.findByUsername(d.username()).filter(other->!other.getId().equals(id)).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Username exists");
        Map<String,Object> body=new HashMap<>();
        body.put("username",d.username());body.put("role",d.role().name());
        if(d.password()!=null&&!d.password().isBlank()){
            if(d.password().length()<8) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password at least 8 characters");
            body.put("password",d.password());
        }
        try {http.exchange(authUrl+"/internal/credentials/"+id,HttpMethod.PUT,new HttpEntity<>(body,headers()),Void.class);}
        catch (RestClientException ex){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Credential update failed",ex);}
        u.edit(d.username(),d.fullName(),d.email(),d.role());
        UserAccount saved=repo.save(u);sync.emit(saved,"UPSERT");
        return UserBuilder.toDTO(saved);
    }
    public void delete(UUID id){
        UserAccount target=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        if(target.getRole()==Role.ADMIN && repo.countByRole(Role.ADMIN)<=1)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Cannot delete the last administrator");
        try {
            http.exchange(authUrl+"/internal/credentials/"+id,HttpMethod.DELETE,new HttpEntity<>(headers()),Void.class);
        } catch(RestClientException ex){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Related service failed; retry the operation",ex);}
        repo.deleteById(id);sync.emit(target,"DELETE");
    }
    public UserDTO internalCreate(InternalUserDTO d){
        if(repo.existsById(d.id()) || repo.existsByUsername(d.username())) throw new ResponseStatusException(HttpStatus.CONFLICT,"User exists");
        UserAccount saved=repo.save(new UserAccount(d.id(),d.username(),d.fullName(),d.email(),d.role()));
        sync.emit(saved,"UPSERT");return UserBuilder.toDTO(saved);
    }
    public void internalDelete(UUID id){repo.findById(id).ifPresent(u->{repo.deleteById(id);sync.emit(u,"DELETE");});}
}
