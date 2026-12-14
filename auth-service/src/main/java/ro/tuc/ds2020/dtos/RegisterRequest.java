package ro.tuc.ds2020.dtos;
import jakarta.validation.constraints.*;
public record RegisterRequest(
    @NotBlank String username, @NotBlank @Size(min=8) String password,
    @NotBlank String fullName, @NotBlank @Email String email
){}
