package ro.tuc.ds2020.entities;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="synchronized_users")
public class SynchronizedUser {
    @Id private UUID id;
    @Column(nullable=false) private String username;
    protected SynchronizedUser(){}
    public SynchronizedUser(UUID id,String username){this.id=id;this.username=username;}
    public UUID getId(){return id;}
    public void setUsername(String username){this.username=username;}
}
