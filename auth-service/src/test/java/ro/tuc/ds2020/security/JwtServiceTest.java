package ro.tuc.ds2020.security;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ro.tuc.ds2020.entities.*;
class JwtServiceTest {
    @Test void signedTokenHasExpectedClaims(){
        JwtService jwt=new JwtService("0123456789abcdef0123456789abcdef0123456789abcdef");
        UUID id=UUID.randomUUID();
        Credential c=new Credential(id,"test","hashed-password",Role.CLIENT);
        var token=jwt.create(c);
        var claims=jwt.parse(token);
        assertEquals(id.toString(),claims.getSubject());
        assertEquals("CLIENT",claims.get("role"));
        assertEquals(0,claims.get("ver",Integer.class));
    }
    @Test void refusesTooShortSecret(){
        assertThrows(IllegalArgumentException.class,()->new JwtService("short"));
    }
}
