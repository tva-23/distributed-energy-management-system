package ro.tuc.ds2020.dtos;
import jakarta.validation.constraints.*;
import ro.tuc.ds2020.entities.Role;
public record UserDetailsDTO(
    @NotBlank @Size(max=100) String username,
    @NotBlank @Size(min=8) String password,
    @NotBlank String fullName,
    @Email @NotBlank String email,
    @NotNull Role role
) {}
