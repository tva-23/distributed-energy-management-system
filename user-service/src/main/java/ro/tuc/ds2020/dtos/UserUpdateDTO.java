package ro.tuc.ds2020.dtos;
import jakarta.validation.constraints.*;
import ro.tuc.ds2020.entities.Role;
public record UserUpdateDTO(
    @NotBlank String username, String password,
    @NotBlank String fullName, @NotBlank @Email String email,
    @NotNull Role role
) {}
