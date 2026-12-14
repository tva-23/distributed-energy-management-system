package ro.tuc.ds2020.entities;
import jakarta.persistence.*;
import java.util.UUID;
@Entity
@Table(name = "user_accounts", uniqueConstraints = @UniqueConstraint(columnNames = "username"))
public class UserAccount {
    @Id private UUID id;
    @Column(nullable = false, unique = true, length = 100) private String username;
    @Column(nullable = false, length = 120) private String fullName;
    @Column(nullable = false, length = 180) private String email;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Role role;
    protected UserAccount() {}
    public UserAccount(UUID id, String username, String fullName, String email, Role role) {
        this.id=id; this.username=username; this.fullName=fullName; this.email=email; this.role=role;
    }
    public UUID getId() {return id;}
    public String getUsername(){return username;}
    public String getFullName(){return fullName;}
    public String getEmail(){return email;}
    public Role getRole(){return role;}
    public void edit(String username,String fullName,String email,Role role){
        this.username=username; this.fullName=fullName; this.email=email; this.role=role;
    }
}
