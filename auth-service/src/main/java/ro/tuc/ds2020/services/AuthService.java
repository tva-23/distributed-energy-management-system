package ro.tuc.ds2020.services;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import io.jsonwebtoken.Claims;
import ro.tuc.ds2020.dtos.*;
import ro.tuc.ds2020.entities.*;
import ro.tuc.ds2020.repositories.CredentialRepository;
import ro.tuc.ds2020.security.JwtService;
import io.jsonwebtoken.JwtException;
@Service
public class AuthService {
    private final CredentialRepository repo;
    private final JwtService jwt;
    private final BCryptPasswordEncoder passwordEncoder=new BCryptPasswordEncoder();
    private final RestTemplate http=new RestTemplate();
    @Value("${services.user-url:http://localhost:8081}") private String userUrl;
    @Value("${services.internal-token}") private String secret;
    @Value("${admin.username:admin}") private String adminName;
    public AuthService(CredentialRepository repo,JwtService jwt){this.repo=repo;this.jwt=jwt;}
    private HttpHeaders headers(){HttpHeaders h=new HttpHeaders();h.set("X-Internal-Token",secret);return h;}
    public AuthResponse login(LoginRequest req){
        Credential c=repo.findByUsername(req.username()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
        if(!passwordEncoder.matches(req.password(),c.getPasswordHash()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
        return new AuthResponse(jwt.create(c),c.getUserId(),c.getUsername(),c.getRole());
    }
    public AuthResponse register(RegisterRequest req){
        if(req.username().equalsIgnoreCase(adminName)||repo.existsByUsername(req.username()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Username unavailable");
        UUID userId=UUID.randomUUID();
        Map<String,Object> profile=new HashMap<>();
        profile.put("id",userId);profile.put("username",req.username());profile.put("fullName",req.fullName());
        profile.put("email",req.email());profile.put("role",Role.CLIENT.name());
        try{http.exchange(userUrl+"/internal/users",HttpMethod.POST,new HttpEntity<>(profile,headers()),Void.class);}
        catch(HttpClientErrorException.Conflict ex){throw new ResponseStatusException(HttpStatus.CONFLICT,"Username unavailable",ex);}
        catch(RestClientException ex){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"User service unavailable",ex);}
        try{
            Credential c=repo.save(new Credential(userId,req.username(),passwordEncoder.encode(req.password()),Role.CLIENT));
            return new AuthResponse(jwt.create(c),c.getUserId(),c.getUsername(),c.getRole());
        }catch(RuntimeException ex){
            try{http.exchange(userUrl+"/internal/users/"+userId,HttpMethod.DELETE,new HttpEntity<>(headers()),Void.class);}
            catch(RestClientException ignored){}
            throw ex;
        }
    }
    public Credential verified(String bearer){
        if(bearer==null||!bearer.startsWith("Bearer "))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Missing token");
        try{
            Claims claims=jwt.parse(bearer.substring(7));
            UUID id=UUID.fromString(claims.getSubject());
            Credential c=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Account removed"));
            Integer version=claims.get("ver",Integer.class);
            if(version==null||version!=c.getTokenVersion()||
               !c.getRole().name().equals(claims.get("role",String.class))||
               !c.getUsername().equals(claims.get("username",String.class)))
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Token revoked");
            return c;
        }catch(JwtException|IllegalArgumentException ex){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid or expired token",ex);
        }
    }
    public void createCredential(CredentialCreateDTO d){
        if(repo.existsById(d.userId())||repo.existsByUsername(d.username()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Credential exists");
        if(d.password().length()<8)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password too short");
        repo.save(new Credential(d.userId(),d.username(),passwordEncoder.encode(d.password()),d.role()));
    }
    public void updateCredential(UUID id,CredentialUpdateDTO d){
        Credential c=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Credential not found"));
        if(repo.findByUsername(d.username()).filter(other->!other.getUserId().equals(id)).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Username exists");
        if(d.password()!=null&&!d.password().isBlank()&&d.password().length()<8)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password too short");
        c.update(d.username(),d.password()==null||d.password().isBlank()?null:passwordEncoder.encode(d.password()),d.role());
        repo.save(c);
    }
    public void deleteCredential(UUID id){repo.deleteById(id);}
    public boolean hasAdmin(){return repo.existsByRole(Role.ADMIN);}
    public void createBootstrap(UUID id,String username,String password){
        if(!hasAdmin())repo.save(new Credential(id,username,passwordEncoder.encode(password),Role.ADMIN));
    }
}
