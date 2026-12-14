package ro.tuc.ds2020.dtos;
import jakarta.validation.constraints.*;
import ro.tuc.ds2020.entities.Role;
import java.util.UUID;
public record InternalUserDTO(
    @NotNull UUID id, @NotBlank String username,
    @NotBlank String fullName, @NotBlank @Email String email, @NotNull Role role
) {}
