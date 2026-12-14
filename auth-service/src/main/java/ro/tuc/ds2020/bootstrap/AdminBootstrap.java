package ro.tuc.ds2020.bootstrap;
import java.util.*;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import ro.tuc.ds2020.services.AuthService;
@Component
public class AdminBootstrap {
    private static final Logger LOG=LoggerFactory.getLogger(AdminBootstrap.class);
    private final AuthService auth;
    private final RestTemplate http=new RestTemplate();
    @Value("${services.user-url}") private String userUrl;
    @Value("${services.internal-token}") private String secret;
    @Value("${admin.username}") private String username;
    @Value("${admin.password}") private String password;
    @Value("${admin.email}") private String email;
    public AdminBootstrap(AuthService auth){this.auth=auth;}
    @Scheduled(fixedDelay=15000,initialDelay=3000)
    public void createInitialAdmin(){
        if(auth.hasAdmin())return;
        UUID id=UUID.randomUUID();
        HttpHeaders headers=new HttpHeaders();headers.set("X-Internal-Token",secret);
        Map<String,Object> profile=Map.of("id",id,"username",username,"fullName","System Administrator",
                                          "email",email,"role","ADMIN");
        try{
            http.exchange(userUrl+"/internal/users",HttpMethod.POST,new HttpEntity<>(profile,headers),Void.class);
            auth.createBootstrap(id,username,password);
            LOG.info("Initial admin created: {}",username);
        }catch(RestClientException ex){LOG.warn("Admin bootstrap waiting for user-service: {}",ex.getMessage());}
    }
}
