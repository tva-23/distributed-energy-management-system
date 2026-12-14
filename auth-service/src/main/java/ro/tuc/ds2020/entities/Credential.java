package ro.tuc.ds2020.entities;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="credentials",uniqueConstraints=@UniqueConstraint(columnNames="username"))
public class Credential {
    @Id private UUID userId;
    @Column(nullable=false,unique=true,length=100) private String username;
    @Column(nullable=false) private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
    @Column(nullable=false) private int tokenVersion=0;
    protected Credential(){}
    public Credential(UUID userId,String username,String passwordHash,Role role){
        this.userId=userId;this.username=username;this.passwordHash=passwordHash;this.role=role;
    }
    public UUID getUserId(){return userId;}
    public String getUsername(){return username;}
    public String getPasswordHash(){return passwordHash;}
    public Role getRole(){return role;}
    public int getTokenVersion(){return tokenVersion;}
    public void update(String username,String hash,Role role){
        this.username=username;this.role=role;if(hash!=null)this.passwordHash=hash;
        this.tokenVersion++;
    }
}
