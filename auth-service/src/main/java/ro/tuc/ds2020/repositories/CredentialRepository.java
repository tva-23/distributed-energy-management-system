package ro.tuc.ds2020.repositories;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.ds2020.entities.*;
public interface CredentialRepository extends JpaRepository<Credential,UUID>{
    Optional<Credential> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByRole(Role role);
}
