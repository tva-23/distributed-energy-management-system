package ro.tuc.ds2020.dtos;
import jakarta.validation.constraints.*;
import ro.tuc.ds2020.entities.Role;
public record CredentialUpdateDTO(@NotBlank String username,String password,@NotNull Role role){}
