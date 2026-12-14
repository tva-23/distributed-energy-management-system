package ro.tuc.ds2020.dtos.builders;
import ro.tuc.ds2020.entities.UserAccount;
import ro.tuc.ds2020.dtos.UserDTO;
public final class UserBuilder {
    private UserBuilder() {}
    public static UserDTO toDTO(UserAccount u) {
        return new UserDTO(u.getId(),u.getUsername(),u.getFullName(),u.getEmail(),u.getRole());
    }
}
