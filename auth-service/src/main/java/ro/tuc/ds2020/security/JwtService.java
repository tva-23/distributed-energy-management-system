package ro.tuc.ds2020.security;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import ro.tuc.ds2020.entities.Credential;
@Service
public class JwtService {
    private final SecretKey key;
    public JwtService(@Value("${security.jwt-secret}") String secret){
        if(secret.getBytes(StandardCharsets.UTF_8).length<32)throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes");
        this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    public String create(Credential c){
        Date now=new Date();
        return Jwts.builder().subject(c.getUserId().toString())
            .claim("username",c.getUsername()).claim("role",c.getRole().name())
            .claim("ver",c.getTokenVersion()).issuedAt(now)
            .expiration(new Date(now.getTime()+2*60*60*1000L))
            .signWith(key).compact();
    }
    public Claims parse(String jwt){return Jwts.parser().verifyWith(key).build().parseSignedClaims(jwt).getPayload();}
}
