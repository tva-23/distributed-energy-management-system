package ro.tuc.ds2020.repositories;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.ds2020.entities.UserAccount;
import ro.tuc.ds2020.entities.Role;
public interface UserRepository extends JpaRepository<UserAccount,UUID> {
    boolean existsByUsername(String username);
    long countByRole(Role role);
    Optional<UserAccount> findByUsername(String username);
}
