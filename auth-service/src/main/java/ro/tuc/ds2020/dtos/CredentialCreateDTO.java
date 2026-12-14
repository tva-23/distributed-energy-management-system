package ro.tuc.ds2020.dtos;
import java.util.UUID;
import jakarta.validation.constraints.*;
import ro.tuc.ds2020.entities.Role;
public record CredentialCreateDTO(
    @NotNull UUID userId, @NotBlank String username,
    @NotBlank String password, @NotNull Role role
){}
