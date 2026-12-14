package ro.tuc.ds2020.dtos;
import java.util.UUID;
import ro.tuc.ds2020.entities.Role;
public record UserDTO(UUID id, String username, String fullName, String email, Role role) {}
